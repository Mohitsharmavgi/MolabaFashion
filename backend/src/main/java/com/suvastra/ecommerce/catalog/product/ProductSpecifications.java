package com.suvastra.ecommerce.catalog.product;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> fromCriteria(ProductSearchCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            if (criteria.isActiveOnly()) {
                predicates.add(cb.isTrue(root.get("active")));
            }

            if (criteria.getCategorySlug() != null) {
                predicates.add(cb.equal(root.get("category").get("slug"), criteria.getCategorySlug()));
            }
            if (criteria.getSubcategorySlug() != null) {
                predicates.add(cb.equal(root.get("subcategory").get("slug"), criteria.getSubcategorySlug()));
            }
            if (criteria.getBrandSlug() != null) {
                predicates.add(cb.equal(root.get("brand").get("slug"), criteria.getBrandSlug()));
            }
            if (criteria.getGender() != null) {
                predicates.add(cb.equal(root.get("gender"), criteria.getGender()));
            }

            if (criteria.getMinPrice() != null || criteria.getMaxPrice() != null) {
                var effectivePrice = cb.diff(
                        root.get("basePrice"),
                        cb.quot(cb.prod(root.get("basePrice"), root.get("discountPercentage")),
                                new BigDecimal("100")));
                if (criteria.getMinPrice() != null) {
                    predicates.add(cb.ge(effectivePrice.as(BigDecimal.class), criteria.getMinPrice()));
                }
                if (criteria.getMaxPrice() != null) {
                    predicates.add(cb.le(effectivePrice.as(BigDecimal.class), criteria.getMaxPrice()));
                }
            }

            if (criteria.getMinRating() != null) {
                predicates.add(cb.ge(root.get("avgRating"), criteria.getMinRating()));
            }

            if (criteria.getColor() != null || criteria.getSize() != null) {
                Join<Object, Object> variants = root.join("variants", JoinType.INNER);
                if (criteria.getColor() != null) {
                    predicates.add(cb.equal(cb.lower(variants.get("color")), criteria.getColor().toLowerCase()));
                }
                if (criteria.getSize() != null) {
                    predicates.add(cb.equal(cb.lower(variants.get("size")), criteria.getSize().toLowerCase()));
                }
            }

            if (criteria.getKeyword() != null && !criteria.getKeyword().isBlank()) {
                String like = "%" + criteria.getKeyword().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("shortDescription")), like)));
            }

            if (Boolean.TRUE.equals(criteria.getFeatured())) {
                predicates.add(cb.isTrue(root.get("featured")));
            }
            if (Boolean.TRUE.equals(criteria.getTrending())) {
                predicates.add(cb.isTrue(root.get("trending")));
            }
            if (Boolean.TRUE.equals(criteria.getNewArrival())) {
                predicates.add(cb.isTrue(root.get("newArrival")));
            }
            if (Boolean.TRUE.equals(criteria.getBestSeller())) {
                predicates.add(cb.isTrue(root.get("bestSeller")));
            }
            if (Boolean.TRUE.equals(criteria.getFestivalSpecial())) {
                predicates.add(cb.isTrue(root.get("festivalSpecial")));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
