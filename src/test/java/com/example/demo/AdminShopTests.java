package com.example.demo;

import com.example.demo.enums.OrderStatus;
import com.example.demo.enums.ProductStatus;
import com.example.demo.model.dtos.*;
import com.example.demo.services.admin.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.sql.init.mode=always", "spring.sql.init.schema-locations=file:./data/catalog.sql",
        "spring.jpa.hibernate.ddl-auto=update", "spring.datasource.url=jdbc:h2:mem:adminshop"})
class AdminShopTests {
    @Autowired private AdminProductService products;
    @Autowired private AdminCategoryService categories;
    @Autowired private AdminOrdersService orders;
    @Autowired private JdbcTemplate db;

    @Test
    void editsExistingPackWithoutDuplicatingOrLosingItsId() {
        int product = db.queryForObject("select product_id from product where sku='YS-CACAO'", Integer.class);
        int pack = db.queryForObject("select variation_id from product_variation where variation_code='YS-CACAO-L'", Integer.class);
        VariationDto variation = new VariationDto();
        variation.setVariationId(pack);
        variation.setVariationCode("YS-CACAO-L");
        variation.setOptionName("Pack");
        variation.setOptionValue("Family pouch");
        variation.setVariationPrice(5.25);
        AdminProductDto dto = new AdminProductDto();
        dto.setId(product);
        dto.setSku("YS-CACAO");
        dto.setProductName("Cocoa bites");
        dto.setStatus(ProductStatus.AVAILABLE);
        dto.setQuantity(8);
        dto.setPrice(2.8);
        dto.setCategoryId(7);
        dto.setVariations(List.of(variation));
        products.updateProduct(dto);
        assertEquals(1, db.queryForObject("select count(*) from product_variation where product_id=?", Integer.class, product));
        assertEquals(5.25, db.queryForObject("select variation_price from product_variation where variation_id=?", Double.class, pack));
        assertEquals(7, db.queryForObject("select category_id from product where product_id=?", Integer.class, product));
        dto.setProductName("Should roll back");
        variation.setVariationId(-1);
        assertThrows(ResponseStatusException.class, () -> products.updateProduct(dto));
        assertEquals("Cocoa bites", db.queryForObject("select product_name from product where product_id=?", String.class, product));
    }

    @Test
    void editsRootAndChildAndProtectsPopulatedCategories() {
        AdminCategoryDto root = categories.getCategory(6);
        assertNull(root.getParentCategoryId());
        root.setCategoryName("Snack cupboard");
        categories.editCategory(6, root);
        assertEquals("Snack cupboard", categories.getCategory(6).getCategoryName());
        root.setParentCategoryId(7);
        assertThrows(ResponseStatusException.class, () -> categories.editCategory(6, root));
        AdminCategoryDto child = categories.getCategory(7);
        child.setParentCategoryId(4);
        categories.editCategory(7, child);
        assertEquals(4, categories.getCategory(7).getParentCategoryId());
        assertThrows(ResponseStatusException.class, () -> categories.deleteCategory(7));
    }

    @Test
    void dashboardUsesStoredSalesAcrossCalendarMonths() {
        var before = orders.dashboard();
        var today = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        db.update("insert into orders(order_date,total_amount,order_status) values (?,?,?),(?,?,?),(?,?,?)",
                Timestamp.valueOf(today), 11.40, OrderStatus.Pending.ordinal(),
                Timestamp.valueOf(today.minusMonths(1)), 4.50, OrderStatus.Delivered.ordinal(),
                Timestamp.valueOf(today), 9.00, OrderStatus.Cancelled.ordinal());
        var after = orders.dashboard();
        assertEquals(before.orders()+3, after.orders());
        assertEquals(0, after.revenue().subtract(before.revenue()).compareTo(new BigDecimal("15.90")));
        assertEquals(6, after.months().size());
        assertEquals(0, after.months().get(5).revenue().subtract(before.months().get(5).revenue()).compareTo(new BigDecimal("11.40")));
        assertEquals(0, after.months().get(4).revenue().subtract(before.months().get(4).revenue()).compareTo(new BigDecimal("4.50")));
    }

    @Test
    void acceptsNestedCategoriesAndRejectsAnAncestorCycle() {
        AdminCategoryDto node = new AdminCategoryDto();
        node.setCategoryName("Nested test category");
        node.setParentCategoryId(7);
        categories.addCategory(node);
        int nested = db.queryForObject("select category_id from category where category_name=?", Integer.class, node.getCategoryName());
        AdminCategoryDto parent = categories.getCategory(7);
        parent.setParentCategoryId(nested);
        assertThrows(ResponseStatusException.class, () -> categories.editCategory(7, parent));
    }

    @Autowired private com.example.demo.controllers.admin.AdminDirectoryController directory;

    @Test
    void brandRegistrySupportsUnusedBrandsAndProtectsAssignedBrands() {
        var created = new com.example.demo.controllers.admin.AdminDirectoryController.BrandEdit(null, "New Pantry Brand");
        directory.saveBrand(created);
        assertTrue(directory.brands().contains("New Pantry Brand"));
        directory.saveBrand(new com.example.demo.controllers.admin.AdminDirectoryController.BrandEdit("New Pantry Brand", "Renamed Pantry Brand"));
        assertFalse(directory.brands().contains("New Pantry Brand"));
        directory.removeBrand("Renamed Pantry Brand");
        assertThrows(ResponseStatusException.class, () -> directory.removeBrand("YourSnacks"));
    }
}
