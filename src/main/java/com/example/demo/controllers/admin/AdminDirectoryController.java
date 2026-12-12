package com.example.demo.controllers.admin;

import com.example.demo.enums.UserRole;
import com.example.demo.model.entities.Brand;
import com.example.demo.model.entities.User;
import jakarta.persistence.EntityManager;
import java.util.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/admin/directory")
@Transactional
public class AdminDirectoryController {
    private final EntityManager db;
    public AdminDirectoryController(EntityManager db) { this.db = db; }

    @GetMapping("/brands")
    public Set<String> brands() {
        Set<String> names = new TreeSet<>();
        names.addAll(db.createQuery("select distinct p.brand from Product p where p.brand is not null and p.brand <> ''", String.class).getResultList());
        names.addAll(db.createQuery("select b.name from Brand b", String.class).getResultList());
        return names;
    }

    public record BrandEdit(String previous, String name) {}
    @PostMapping("/brands")
    public void saveBrand(@RequestBody BrandEdit edit) {
        String name = edit.name() == null ? "" : edit.name().trim();
        if (name.isBlank() || name.length() > 255) throw new ResponseStatusException(BAD_REQUEST);
        Set<String> names = brands();
        if (edit.previous() != null && !names.contains(edit.previous())) throw new ResponseStatusException(NOT_FOUND);
        if (names.stream().anyMatch(n -> n.equalsIgnoreCase(name) && !n.equals(edit.previous())))
            throw new ResponseStatusException(CONFLICT, "Brand already exists");
        Brand brand = db.createQuery("from Brand where name = :old", Brand.class).setParameter("old", edit.previous()).getResultStream().findFirst().orElseGet(Brand::new);
        brand.setName(name);
        db.persist(brand);
        if (edit.previous() != null)
            db.createQuery("update Product set brand = :name where brand = :old").setParameter("name", name).setParameter("old", edit.previous()).executeUpdate();
    }

    @DeleteMapping("/brands")
    public void removeBrand(@RequestParam String name) {
        if (db.createQuery("select count(p) from Product p where brand = :name", Long.class).setParameter("name", name).getSingleResult() > 0)
            throw new ResponseStatusException(CONFLICT, "Move products before deleting this brand");
        db.createQuery("delete from Brand where name = :name").setParameter("name", name).executeUpdate();
    }

    public record Customer(int id, String username, String fullName, String email, boolean enabled) {}
    @GetMapping("/customers")
    public List<Customer> customers() {
        return db.createQuery("from User where userRole = :role order by username", User.class)
            .setParameter("role", UserRole.CUSTOMER).getResultList().stream()
            .map(u -> new Customer(u.getUserId(), u.getUsername(), u.getFullName(), u.getEmail(), u.isEnabled())).toList();
    }

    @PutMapping("/customers/{id}/enabled")
    public void enable(@PathVariable int id, @RequestBody boolean enabled) {
        User user = db.find(User.class, id);
        if (user == null || user.getUserRole() != UserRole.CUSTOMER) throw new ResponseStatusException(NOT_FOUND);
        user.setDisabled(!enabled);
    }
}