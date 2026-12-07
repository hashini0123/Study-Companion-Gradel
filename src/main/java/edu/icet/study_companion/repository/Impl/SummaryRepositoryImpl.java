package edu.icet.study_companion.repository.Impl;

import edu.icet.study_companion.entity.Summary;
import edu.icet.study_companion.repository.SummaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class SummaryRepositoryImpl implements SummaryRepository {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Summary save(Summary summary) {
        String sql = "INSERT INTO summaries (document_id, summary_text, created_at) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, summary.getDocument_id());
            ps.setString(2, summary.getSummary_text());
            ps.setTimestamp(3, Timestamp.valueOf(summary.getCreated_at()));
            return ps;
        }, keyHolder);

        summary.setId(keyHolder.getKey().longValue());
        return summary;
    }

    @Override
    public Summary findByDocumentId(Long documentId) {
        String sql = "SELECT * FROM summaries WHERE document_id = ? ORDER BY id DESC LIMIT 1";
        List<Summary> result = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Summary summary = new Summary();
            summary.setId(rs.getLong("id"));
            summary.setDocument_id(rs.getLong("document_id"));
            summary.setSummary_text(rs.getString("summary_text"));
            Timestamp ts = rs.getTimestamp("created_at");
            summary.setCreated_at(ts != null ? ts.toLocalDateTime() : null);
            return summary;
        }, documentId);
        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public void deleteByDocumentId(Long documentId) {
        jdbcTemplate.update("DELETE FROM summaries WHERE document_id = ?", documentId);
    }
}