package com.kh.rupp_dev.boukryuniversity.utils;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CodeGenerator {

    private final EntityManager entityManager;

    public String nextCode(String tableName, String codeColumn, String prefix) {
        validateIdentifier(tableName, "table name");
        validateIdentifier(codeColumn, "code column");

        String lockKey = tableName + "." + codeColumn;
        entityManager.createNativeQuery(
                        "SELECT pg_advisory_xact_lock(hashtext(:lockKey))")
                .setParameter("lockKey", lockKey)
                .getSingleResult();

        String quotedTable = quoteIdentifier(tableName);
        String quotedColumn = quoteIdentifier(codeColumn);
        String maxQuery = "SELECT COALESCE(MAX((regexp_replace(" + quotedColumn
                + ", '[^0-9]', '', 'g'))::bigint), 0) FROM " + quotedTable;

        Number result = (Number) entityManager.createNativeQuery(maxQuery).getSingleResult();
        long nextNumber = result.longValue() + 1;

        return prefix + String.format("%04d", nextNumber);
    }

    private void validateIdentifier(String identifier, String description) {
        if (identifier == null || !identifier.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            throw new IllegalArgumentException("Invalid " + description + ": " + identifier);
        }
    }

    private String quoteIdentifier(String identifier) {
        return "\"" + identifier.replace("\"", "\"\"") + "\"";
    }
}
