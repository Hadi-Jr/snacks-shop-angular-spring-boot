package com.example.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;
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
@Sql(statements = {"update product set quantity=1 where sku='YS-CRAN'", "update product set quantity=14 where sku='YS-CACAO'", "update product_variation set variation_price=4.50 where variation_code='YS-CACAO-L'"}, executionPhase=Sql.ExecutionPhase.AFTER_TEST_METHOD)
@AutoConfigureMockMvc
class CheckoutTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate db;
    private final MockHttpSession session = new MockHttpSession();
    private String token;

    private MockHttpServletRequestBuilder shopper(MockHttpServletRequestBuilder request) {
        if (token != null) request.header("Authorization", "Bearer " + token);
        return request.session(session);
    }

    @Test
    void upgradeRemovesLegacyCardColumnsAndPreservesOrderTotals() throws Exception {
        try (var connection = java.sql.DriverManager.getConnection("jdbc:h2:mem:" + UUID.randomUUID());
             var statement = connection.createStatement()) {
            statement.execute("create table orders(total_amount decimal(10,2), card_number varchar, card_holder_name varchar, card_expiration_date varchar, card_cvc varchar)");
            statement.execute("insert into orders(total_amount) values (11.40)");
            var migration = new org.springframework.core.io.ClassPathResource("schema.sql");
            org.springframework.jdbc.datasource.init.ScriptUtils.executeSqlScript(connection, migration);
            org.springframework.jdbc.datasource.init.ScriptUtils.executeSqlScript(connection, migration);
            try (var rows = statement.executeQuery("select * from orders")) {
                assertEquals(1, rows.getMetaData().getColumnCount());
                org.junit.jupiter.api.Assertions.assertTrue(rows.next());
                assertEquals(new java.math.BigDecimal("11.40"), rows.getBigDecimal("total_amount"));
            }
        }
    }

    private int product(String sku) {
        return db.queryForObject("select product_id from product where sku=?", Integer.class, sku);
    }

    private int stock(String sku) {
        return db.queryForObject("select quantity from product where sku=?", Integer.class, sku);
    }

    private String delivery(int cart) throws Exception {
        return mapper.writeValueAsString(Map.of("cartId", cart, "email", "shopper@example.test", "name", "Demo Shopper",
                "street", "12 Market St", "city", "Sofia", "zip", "1000", "country", "Bulgaria"));
    }

    private MockHttpServletRequestBuilder checkout(String endpoint, String body) {
        return shopper(post(endpoint).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void savesReceiptAndDeductsStockOnce(boolean customer) throws Exception {
        String group = customer ? "/customer" : "/guest";
        String add = group + "/cart/add-to-cart/";
        String getCart = "/guest/cart/get-guest-cart";
        String history = "/guest/order/get-guest-order";
        if (customer) {
            String account = mapper.writeValueAsString(Map.of("username", "checkout-shopper", "password", UUID.randomUUID().toString()));
            mvc.perform(post("/signup").contentType(MediaType.APPLICATION_JSON).content(account)).andExpect(status().isCreated());
            JsonNode user = mapper.readTree(mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content(account))
                    .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
            token = user.get("token").asText();
            int id = user.get("userId").asInt();
            add += id + "/";
            getCart = "/customer/cart/get-user-cart/" + id;
            history = "/customer/order/get-customer-order/" + id;
        }
        int pack = db.queryForObject("select variation_id from product_variation where variation_code='YS-CACAO-L'", Integer.class);
        mvc.perform(shopper(post(add + product("YS-CRAN") + "/1"))).andExpect(status().isOk());
        mvc.perform(shopper(post(add + product("YS-CACAO") + "/2").param("variationId", "" + pack))).andExpect(status().isOk());
        JsonNode cart = mapper.readTree(mvc.perform(shopper(get(getCart))).andExpect(jsonPath("$.totalAmount").value(11.4))
                .andReturn().getResponse().getContentAsString());
        String body = delivery(cart.get("cartId").asInt());
        String endpoint = group + "/order/place-order";
        mvc.perform(checkout(endpoint, body.replace("shopper@example.test", "invalid"))).andExpect(status().isBadRequest());
        mvc.perform(post("/guest/order/place-order").session(new MockHttpSession()).contentType(MediaType.APPLICATION_JSON)
                .content(body)).andExpect(status().isNotFound());
        JsonNode receipt = mapper.readTree(mvc.perform(checkout(endpoint, body)).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAmount").value(11.4)).andExpect(jsonPath("$.products[1].price").value(4.5))
                .andExpect(jsonPath("$.products[1].quantity").value(2)).andReturn().getResponse().getContentAsString());
        String number = receipt.get("orderNumber").asText();
        org.junit.jupiter.api.Assertions.assertEquals("ORD-" + receipt.get("orderId").asInt(), number);
        mvc.perform(checkout(endpoint, body)).andExpect(jsonPath("$.orderNumber").value(number));
        assertEquals(0, stock("YS-CRAN"));
        assertEquals(12, stock("YS-CACAO"));
        mvc.perform(shopper(get(getCart))).andExpect(jsonPath("$.cartItems").isEmpty());
        db.update("update product_variation set variation_price=7 where variation_id=?", pack);
        mvc.perform(shopper(get(history))).andExpect(jsonPath("$[0].products[1].price").value(4.5));
        if (!customer) {
            mvc.perform(get("/guest/order/get-guest-order-by-number/" + number).session(new MockHttpSession())).andExpect(status().isNotFound());
            mvc.perform(shopper(get("/guest/order/get-guest-order-by-number/" + number))).andExpect(jsonPath("$.totalAmount").value(11.4));
        }
    }

    private String lastUnitCart(MockHttpSession owner) throws Exception {
        mvc.perform(post("/guest/cart/add-to-cart/" + product("YS-CRAN") + "/1").session(owner))
                .andExpect(status().isOk());
        String body = mvc.perform(get("/guest/cart/get-guest-cart").session(owner)).andReturn().getResponse().getContentAsString();
        return delivery(mapper.readTree(body).get("cartId").asInt());
    }

    @Test
    void twoGuestsCannotBuyTheSameLastUnit() throws Exception {
        MockHttpSession second = new MockHttpSession();
        String firstCart = lastUnitCart(session);
        String secondCart = lastUnitCart(second);
        var start = new java.util.concurrent.CountDownLatch(1);
        var pool = java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            var first = pool.submit(() -> {
                start.await();
                return mvc.perform(post("/guest/order/place-order").session(session).contentType(MediaType.APPLICATION_JSON)
                        .content(firstCart)).andReturn().getResponse().getStatus();
            });
            var other = pool.submit(() -> {
                start.await();
                return mvc.perform(post("/guest/order/place-order").session(second).contentType(MediaType.APPLICATION_JSON)
                        .content(secondCart)).andReturn().getResponse().getStatus();
            });
            start.countDown();
            assertEquals(java.util.Set.of(200, 409), java.util.Set.of(first.get(), other.get()));
            assertEquals(0, stock("YS-CRAN"));
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void insufficientStockRollsBackEarlierLines() throws Exception {
        int plain = product("YS-CRAN");
        int bites = product("YS-CACAO");
        int pack = db.queryForObject("select variation_id from product_variation where variation_code='YS-CACAO-L'", Integer.class);
        mvc.perform(shopper(post("/guest/cart/add-to-cart/" + plain + "/1"))).andExpect(status().isOk());
        mvc.perform(shopper(post("/guest/cart/add-to-cart/" + bites + "/2").param("variationId", "" + pack))).andExpect(status().isOk());
        String cart = mvc.perform(shopper(get("/guest/cart/get-guest-cart"))).andReturn().getResponse().getContentAsString();
        int id = mapper.readTree(cart).get("cartId").asInt();
        db.update("update product set quantity=1 where product_id=?", bites);
        mvc.perform(checkout("/guest/order/place-order", delivery(id))).andExpect(status().isConflict());
        assertEquals(1, stock("YS-CRAN"));
        assertEquals(0, db.queryForObject("select count(*) from orders where cart_id=?", Integer.class, id));
        mvc.perform(shopper(get("/guest/cart/get-guest-cart"))).andExpect(jsonPath("$.cartItems.length()").value(2));
    }

    @Autowired private com.example.demo.services.general.OrderService orderService;

    @Test
    void cancellingAPendingOrderRestoresInventoryOnce() throws Exception {
        mvc.perform(shopper(post("/guest/cart/add-to-cart/" + product("YS-CRAN") + "/1"))).andExpect(status().isOk());
        String cart = mvc.perform(shopper(get("/guest/cart/get-guest-cart"))).andReturn().getResponse().getContentAsString();
        int cartId = mapper.readTree(cart).get("cartId").asInt();
        var result = mvc.perform(checkout("/guest/order/place-order", delivery(cartId))).andExpect(status().isOk());
        int id = mapper.readTree(result.andReturn().getResponse().getContentAsString()).get("orderId").asInt();
        assertEquals(0, stock("YS-CRAN"));
        orderService.changeStatus(id, com.example.demo.enums.OrderStatus.Cancelled);
        orderService.changeStatus(id, com.example.demo.enums.OrderStatus.Cancelled);
        assertEquals(1, stock("YS-CRAN"));
        org.junit.jupiter.api.Assertions.assertThrows(org.springframework.web.server.ResponseStatusException.class,
            () -> orderService.changeStatus(id, com.example.demo.enums.OrderStatus.Shipped));
    }
}
