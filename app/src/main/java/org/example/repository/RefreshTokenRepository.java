package org.example.repository;

import org.example.entities.RefreshToken;
import org.example.entities.UserInfo;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends CrudRepository<RefreshToken, Integer>
{

    // Writes an SQL query - SELECT * FROM RefreshToken WHERE token = token
    Optional<RefreshToken> findByToken(String token);

    // Delete refresh token by user info
    void deleteByUserInfo(UserInfo userInfo);

}
