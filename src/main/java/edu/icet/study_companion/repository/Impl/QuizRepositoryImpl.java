package edu.icet.study_companion.repository.Impl;

import edu.icet.study_companion.dto.QuizHistoryDTO;
import edu.icet.study_companion.entity.Quiz;
import edu.icet.study_companion.entity.QuizAttempt;
import edu.icet.study_companion.repository.QuizRepository;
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
public class QuizRepositoryImpl implements QuizRepository {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Quiz save(Quiz quiz) {
        String sql = "INSERT INTO quizzes (document_id, title, total_question, difficulty, generated_by, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, quiz.getDocument_id());
            ps.setString(2, quiz.getTitle());
            ps.setInt(3, quiz.getTotal_question());
            ps.setString(4, quiz.getDifficulty());
            ps.setString(5, quiz.getGenerated_by());
            ps.setTimestamp(6, Timestamp.valueOf(quiz.getCreated_at()));
            return ps;
        }, keyHolder);

        quiz.setId(keyHolder.getKey().longValue());
        return quiz;
    }

    @Override
    public Quiz findById(Long id) {
        List<Quiz> result = jdbcTemplate.query("SELECT * FROM quizzes WHERE id = ?", (rs, rowNum) -> {
            Quiz quiz = new Quiz();
            quiz.setId(rs.getLong("id"));
            quiz.setDocument_id(rs.getLong("document_id"));
            quiz.setTitle(rs.getString("title"));
            quiz.setTotal_question(rs.getInt("total_question"));
            quiz.setDifficulty(rs.getString("difficulty"));
            quiz.setGenerated_by(rs.getString("generated_by"));
            Timestamp ts = rs.getTimestamp("created_at");
            quiz.setCreated_at(ts != null ? ts.toLocalDateTime() : null);
            return quiz;
        }, id);
        return result.isEmpty() ? null : result.get(0);
    }

    // quizzes වල user_id නැති නිසා, document එකේ අයිතිකාරයා quiz එකේ අයිතිකාරයා
    @Override
    public Long findOwnerId(Long quizId) {
        String sql = "SELECT d.user_id FROM quizzes z JOIN documents d ON d.id = z.document_id WHERE z.id = ?";
        List<Long> result = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong(1), quizId);
        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public QuizAttempt saveAttempt(QuizAttempt attempt) {
        String sql = "INSERT INTO quiz_attempts (quiz_id, user_id, marks, submitted_at) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, attempt.getQuiz_id());
            ps.setLong(2, attempt.getUser_id());
            ps.setInt(3, attempt.getMarks());
            ps.setTimestamp(4, Timestamp.valueOf(attempt.getSubmitted_at()));
            return ps;
        }, keyHolder);

        attempt.setId(keyHolder.getKey().longValue());
        return attempt;
    }

    @Override
    public List<QuizHistoryDTO> findHistoryByUserId(Long userId) {
        String sql = "SELECT a.quiz_id, a.marks, z.total_question, a.submitted_at "
                + "FROM quiz_attempts a JOIN quizzes z ON z.id = a.quiz_id "
                + "WHERE a.user_id = ? ORDER BY a.submitted_at DESC";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Timestamp ts = rs.getTimestamp("submitted_at");
            return new QuizHistoryDTO(
                    rs.getLong("quiz_id"),
                    rs.getInt("marks"),
                    rs.getInt("total_question"),
                    ts != null ? ts.toLocalDateTime() : null);
        }, userId);
    }
}