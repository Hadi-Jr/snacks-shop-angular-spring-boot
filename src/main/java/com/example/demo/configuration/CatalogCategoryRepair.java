package com.example.demo.configuration;

import java.nio.charset.StandardCharsets;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CatalogCategoryRepair implements ApplicationRunner {
    private final JdbcTemplate db;
    public CatalogCategoryRepair(JdbcTemplate db) { this.db = db; }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) throws Exception {
        // Original catalog exports omitted category foreign keys. Keep every existing assignment.
        String mappings = new ClassPathResource("catalog-categories.tsv").getContentAsString(StandardCharsets.UTF_8);
        for (String line : mappings.lines().toList()) {
            String[] fields = line.split("\t");
            int category = Integer.parseInt(fields[1]);
            db.update("update product set category_id=? where sku=? and category_id is null " +
                "and exists(select 1 from category where category_id=? and category_name=?)",
                category, fields[0], category, fields[2]);
        }
    }
}