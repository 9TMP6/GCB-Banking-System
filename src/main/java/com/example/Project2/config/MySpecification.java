package com.example.Project2.config;

import com.example.Project2.entity.HistoryTransaction;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

public class MySpecification {
    public static Specification<HistoryTransaction> filterById(String id) {
        return (root, query, cb) -> {
            if (id == null || id.isBlank()) return null;
            return cb.equal(root.get("id"), id);
        };
    }

    public static Specification<HistoryTransaction> filterBySource(String source) {
        return (root, query, cb) -> {
            if (source == null || source.isBlank()) return null;
            return cb.like(cb.lower(root.get("source")), "%" + source.trim().toLowerCase() + "%");
        };
    }

    public static Specification<HistoryTransaction> filterByTarget(String target) {
        return (root, query, cb) -> {
            if (target == null || target.isBlank()) return null;
            return cb.like(cb.lower(root.get("target")), "%" + target.trim().toLowerCase() + "%");
        };
    }

    public static Specification<HistoryTransaction> filterByAmount(Double min, Double max) {
        return (root, query, cb) -> {
            if (min == null && max == null) return null;
            if (min != null && max != null) {
                if (min < 0 || min > max) return null;
                return cb.between(root.get("amount"), min, max);
            }
            if (min != null) return cb.greaterThanOrEqualTo(root.get("amount"), min);
            return cb.lessThanOrEqualTo(root.get("amount"), max);
        };
    }

    public static Specification<HistoryTransaction> filterByTime(Instant start, Instant end) {
        return (root, query, cb) -> {
            if (start == null && end == null) return null;
            if (start != null && end != null) {
                if (end.isBefore(start)) return null;
                return cb.between(root.get("time"), start, end);
            }
            if (start != null) return cb.greaterThanOrEqualTo(root.get("time"), start);
            return cb.lessThanOrEqualTo(root.get("time"), end);
        };
    }

    public static Specification<HistoryTransaction> filterByContent(String content) {
        return (root, query, cb) -> {
            if (content == null || content.isBlank()) return null;
            return cb.like(cb.lower(root.get("content")), "%" + content.trim().toLowerCase() + "%");
        };
    }

    public static Specification<HistoryTransaction> filterByNumberCard(String numberCard) {
        return (root, query, cb) -> {
            if (numberCard == null || numberCard.isBlank()) return null;
            return cb.equal(root.get("card").get("numberCard"), numberCard.trim());
        };
    }

    public static Specification<HistoryTransaction> filterByNumberAccount(String numberAccount) {
        return (root, query, cb) -> {
            if (numberAccount == null || numberAccount.isBlank()) return null;
            return cb.equal(root.get("account").get("numberAccount"), numberAccount.trim());
        };
    }
}