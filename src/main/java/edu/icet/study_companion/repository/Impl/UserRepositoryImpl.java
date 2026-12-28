package edu.icet.study_companion.repository.Impl;

import edu.icet.study_companion.entity.User;
import edu.icet.study_companion.repository.UserRepository;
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
public class UserRepositoryImpl implements UserRepository {

    private final JdbcTemplate jdbcTemplate;

    // row එකක් User object එකකට convert කරන mapper එක (හැම method එකම මේක පාවිච්චි කරනවා)
    private final RowMapper<User> userMapper = (rs, rowNum) -> {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUser_name(rs.getString("user_name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        Timestamp ts = rs.getTimestamp("created_at");
        user.setCreated_at(ts != null ? ts.toLocalDateTime() : null);
        return user;
    };

    @Override
    public User findById(Long id) {
        List<User> result = jdbcTemplate.query("SELECT * FROM users WHERE id = ?", userMapper, id);
        return result.isEmpty() ? null : result.get(0);       // නැත්නම් null (exception නෑ)
    }

    @Override
    public User findByEmail(String email) {
        List<User> result = jdbcTemplate.query("SELECT * FROM users WHERE email = ?", userMapper, email);
        return result.isEmpty() ? null : result.get(0);       // නැත්නම් null (exception නෑ)
    }

    @Override
    public User save(User user) {
        String sql = "INSERT INTO users (user_name, email, password, role, created_at) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUser_name());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole());
            ps.setTimestamp(5, Timestamp.valueOf(user.getCreated_at()));
            return ps;
        }, keyHolder);

        user.setId(keyHolder.getKey().longValue());
        return user;
    }

    @Override
    public boolean existsByEmail(String email) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, email);
        return count != null && count > 0;
    }

    // UserRepository interface එකේ update() නැත්නම් මේ method එක අයින් කරන්න
    @Override
    public User update(Long id, String userName, String email) {
        jdbcTemplate.update("UPDATE users SET user_name = ?, email = ? WHERE id = ?", userName, email, id);
        return findById(id);
    }
}