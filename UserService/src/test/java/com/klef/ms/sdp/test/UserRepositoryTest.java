package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;

import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.repository.UserRepository;

// Runs against the real UserService database, like SOAWORKSPACE's UserRepositoryTest.
// Each test runs in a transaction that is rolled back, so nothing is left behind;
// ddl-auto=none makes sure the tests never change the tables.
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=none")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest
{
    @Autowired
    private UserRepository repository;

    private User save(String email, String role)
    {
        return repository.saveAndFlush(User.builder().email(email).password("hashed").role(role).build());
    }

    @Test
    void testSaveAndFindByEmail()
    {
        User saved = save("repo.test.rider@urbanglide.com", "ROLE_RIDER");
        assertNotNull(saved.getId());

        Optional<User> found = repository.findByEmail("repo.test.rider@urbanglide.com");
        assertTrue(found.isPresent());
        assertEquals("ROLE_RIDER", found.get().getRole());
        assertEquals(saved.getId(), found.get().getId());
    }

    @Test
    void testFindByUnknownEmail()
    {
        assertFalse(repository.findByEmail("nobody.repo.test@urbanglide.com").isPresent());
    }

    @Test
    void testEmailIsUniqueInTheDatabase()
    {
        save("repo.test.dup@urbanglide.com", "ROLE_RIDER");
        assertThrows(DataIntegrityViolationException.class, () -> save("repo.test.dup@urbanglide.com", "ROLE_DRIVER"));
    }

    @Test
    void testDefaultRoleIsRider()
    {
        User saved = repository.saveAndFlush(User.builder().email("repo.test.default@urbanglide.com").password("hashed").build());
        assertEquals("ROLE_RIDER", saved.getRole());
    }
}
