package com.example.draft;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
class DraftService {
    private final JdbcTemplate db;
    private final ObjectMapper json;

    DraftService(JdbcTemplate db, ObjectMapper json) {
        this.db = db;
        this.json = json;
    }

    record Created(UUID draftId) {
    }

    @Transactional
    Created create(JsonNode document) throws Exception {
        if (document == null || document.isNull()) throw new IllegalArgumentException("draft document is required");
        UUID id = UuidV7.next();
        db.update("insert into draught.draft(draft_id,document,created_at) values (?,?::jsonb,now())", id, json.writeValueAsString(document));
        return new Created(id);
    }

    Map<String, Object> get(UUID id) {
        return db.query("select draft_id,document,created_at from draught.draft where draft_id=?", rs -> {
            if (!rs.next()) throw new NoSuchElementException("Draft not found: " + id);
            try {
                return Map.of("draftId", rs.getObject("draft_id", UUID.class), "document", json.readTree(rs.getString("document")), "createdAt", rs.getTimestamp("created_at").toInstant());
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }, id);
    }
}
