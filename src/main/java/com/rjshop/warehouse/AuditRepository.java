package com.rjshop.warehouse;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/** AUDIT_DB: shared audit trail (CustomerCare writes here too). */
@Repository
public class AuditRepository {

    private static final String APP = "WarehouseApp";
    private final JdbcTemplate jdbc;

    public AuditRepository(@Qualifier("auditJdbc") JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void log(String type, String entity, String key, String payload) {
        jdbc.update("EXEC dbo.usp_LogEvent ?, ?, ?, ?, ?", APP, type, entity, key, payload);
    }

    public List<Map<String, Object>> recent() {
        return jdbc.queryForList("SELECT TOP 50 SourceApp, EventType, EntityName, EntityKey, Payload, CreatedAt FROM dbo.AuditEvents ORDER BY CreatedAt DESC");
    }
}
