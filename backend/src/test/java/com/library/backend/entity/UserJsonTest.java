package com.library.backend.entity;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

/** Reviews are returned with their author, so whatever User serializes is visible to every member. */
class UserJsonTest {

    @Test
    void reviewAuthorDoesNotExposePrivateFields() {
        User user = new User();
        user.setId(7L);
        user.setEmail("reader@example.test");
        user.setName("Reader");
        user.setPassword("secret");
        user.setPhoneNumber("555");
        user.setAddress("Home");
        Review review = new Review();
        review.setUser(user);
        review.setStars(5);

        JsonNode author = new ObjectMapper().findAndRegisterModules().valueToTree(review).get("user");

        assertThat(author.has("password")).isFalse();
        assertThat(author.has("phoneNumber")).isFalse();
        assertThat(author.has("address")).isFalse();
        // The frontend needs these two (ReviewService.ts).
        assertThat(author.get("id").asLong()).isEqualTo(7L);
        assertThat(author.get("username").asText()).isEqualTo("reader@example.test");
    }
}
