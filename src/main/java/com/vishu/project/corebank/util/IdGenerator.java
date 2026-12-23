package com.vishu.project.corebank.util;

import com.vishu.project.corebank.model.AccountType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class IdGenerator {

    private final JdbcTemplate jdbcTemplate;

    public IdGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String nextCustomerId() {
        return String.format("CUST%06d", next("customer_id_seq"));
    }

    public String nextAccountNumber(AccountType type) {
        String prefix = (type == AccountType.SAVINGS) ? "SAV" : "CUR";
        return String.format("%s%08d", prefix, next("account_number_seq"));
    }

    private long next(String sequenceName) {
        Long value = jdbcTemplate.queryForObject("select nextval('" + sequenceName + "')", Long.class);
        if (value == null) {
            throw new IllegalStateException("Could not read sequence " + sequenceName);
        }
        return value;
    }
}
