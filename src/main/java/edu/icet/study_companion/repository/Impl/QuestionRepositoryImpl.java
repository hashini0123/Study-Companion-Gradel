package edu.icet.study_companion.repository.Impl;

import edu.icet.study_companion.entity.Question;
import edu.icet.study_companion.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class QuestionRepositoryImpl implements QuestionRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Question> mapper = (rs, rowNum) -> {
        Question q = new Question();
        q.setId(rs.getLong("id"));
        q.setId(rs.getLong("document_id"));
        q.setQuestion(rs.getString("question"));
        q.setCorrect_option(rs.getString("answer"));
        Timestamp ts = rs.getTimestamp("created_at");
        q.setCreate_at(ts != null ? ts.toLocalDateTime() : null);
        return q;
    };

    @Override
    public Question save(Question q) {
        String sql = "INSERT INTO questions (document_id, question, answer, created_at) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, q.getId());
            ps.setString(2, q.getQuestion());
            ps.setString(3, q.getCorrect_option());
            ps.setTimestamp(4, Timestamp.valueOf(q.getCreate_at()));
            return ps;
        }, keyHolder);

        q.setId(keyHolder.getKey().longValue());
        return q;
    }

    @Override
    public List<Question> findByDocumentId(Long documentId) {
        return jdbcTemplate.query("SELECT * FROM questions WHERE document_id = ? ORDER BY id", mapper, documentId);
    }

    @Override
    public List<Question> findByQuizId(Long quizId) {
        String sql = "SELECT q.* FROM questions q JOIN quiz_questions qq ON qq.question_id = q.id "
                + "WHERE qq.quiz_id = ? ORDER BY q.id";
        return jdbcTemplate.query(sql, mapper, quizId);
    }
}