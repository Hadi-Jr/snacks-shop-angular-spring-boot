package com.example.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"spring.sql.init.mode=always", "spring.sql.init.schema-locations=file:./data/catalog.sql",
        "spring.jpa.hibernate.ddl-auto=update"})
@AutoConfigureMockMvc
class CartTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate db;
    private final MockHttpSession session = new MockHttpSession();
    private String token;

    private MockHttpServletRequestBuilder shopper(MockHttpServletRequestBuilder request) {
        if (token != null) request.header("Authorization", "Bearer " + token);
        return request.session(session);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void managesPlainAndPackItemsWithinStock(boolean customer) throws Exception {
        String add = "/guest/cart/add-to-cart/";
        String cart = "/guest/cart/get-guest-cart";
        if (customer) {
            String account = mapper.writeValueAsString(Map.of("username", "cart-shopper", "password", UUID.randomUUID().toString()));
            mvc.perform(post("/signup").contentType(MediaType.APPLICATION_JSON).content(account)).andExpect(status().isCreated());
            String body = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content(account))
                    .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
            JsonNode user = mapper.readTree(body);
            token = user.get("token").asText();
            add = "/customer/cart/add-to-cart/" + user.get("userId") + "/";
            cart = "/customer/cart/get-user-cart/" + user.get("userId");
        }
        int plain = productId("YS-CRAN");
        int bites = productId("YS-CACAO");
        int pack = db.queryForObject("select variation_id from product_variation where variation_code='YS-CACAO-L'", Integer.class);
        mvc.perform(shopper(get(cart))).andExpect(jsonPath("$.cartItems").isEmpty());
        mvc.perform(shopper(post(add + plain + "/1"))).andExpect(status().isOk());
        mvc.perform(shopper(post(add + plain + "/1"))).andExpect(status().isConflict());
        mvc.perform(shopper(post(add + productId("YS-APPLE") + "/1"))).andExpect(status().isConflict());
        mvc.perform(shopper(post(add + bites + "/1"))).andExpect(status().isBadRequest());
        mvc.perform(shopper(post(add + bites + "/2").param("variationId", String.valueOf(pack)))).andExpect(status().isOk());
        String body = mvc.perform(shopper(get(cart))).andExpect(jsonPath("$.totalAmount").value(11.4))
                .andReturn().getResponse().getContentAsString();
        JsonNode lines = mapper.readTree(body).get("cartItems");
        assertEquals(2, lines.size());
        for (JsonNode line : lines) {
            int id = line.get("cartItemId").asInt();
            mvc.perform(delete("/general/cartItem/remove-item/" + id).session(new MockHttpSession())).andExpect(status().isNotFound());
            if (line.get("productId").asInt() == bites) {
                mvc.perform(shopper(post("/general/cartItem/increase-quantity/" + id))).andExpect(status().isOk());
                mvc.perform(shopper(post("/general/cartItem/decrease-quantity/" + id))).andExpect(status().isOk());
                mvc.perform(shopper(get(cart))).andExpect(jsonPath("$.cartItems[?(@.orderVolume == 2)]").isNotEmpty());
            }
            mvc.perform(shopper(delete("/general/cartItem/remove-item/" + id))).andExpect(status().isOk());
        }
        mvc.perform(shopper(get(cart))).andExpect(jsonPath("$.cartItems").isEmpty()).andExpect(jsonPath("$.totalAmount").value(0.0));
    }

    private int productId(String sku) {
        return db.queryForObject("select product_id from product where sku=?", Integer.class, sku);
    }
}
