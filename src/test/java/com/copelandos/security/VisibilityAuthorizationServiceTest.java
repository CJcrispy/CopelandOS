package com.copelandos.security;

import com.copelandos.books.entity.Book;
import com.copelandos.common.enums.Visibility;
import com.copelandos.users.entity.Role;
import com.copelandos.users.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class VisibilityAuthorizationServiceTest {

    private final VisibilityAuthorizationService service = new VisibilityAuthorizationService();
    private final User author = user(Role.MEMBER);
    private final User otherMember = user(Role.MEMBER);
    private final User guest = user(Role.GUEST);
    private final User owner = user(Role.OWNER);

    @Test
    void familyContentIsForSignedInFamilyOnly() {
        assertThat(canView(author, Visibility.FAMILY)).isTrue();
        assertThat(canView(otherMember, Visibility.FAMILY)).isTrue();
        assertThat(canView(owner, Visibility.FAMILY)).isTrue();
        assertThat(canView(guest, Visibility.FAMILY)).isFalse();
        assertThat(canView(null, Visibility.FAMILY)).isFalse();
    }

    @Test
    void privateContentIsForItsAuthorAndTheOwnerRole() {
        assertThat(canView(author, Visibility.PRIVATE)).isTrue();
        assertThat(canView(owner, Visibility.PRIVATE)).isTrue();
        assertThat(canView(otherMember, Visibility.PRIVATE)).isFalse();
        assertThat(canView(guest, Visibility.PRIVATE)).isFalse();
        assertThat(canView(null, Visibility.PRIVATE)).isFalse();
    }

    private boolean canView(User viewer, Visibility visibility) {
        Book book = new Book();
        book.setOwner(author);
        return service.canView(viewer == null ? null : UserPrincipal.from(viewer), book, visibility);
    }

    private static User user(String role) {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", UUID.randomUUID());
        user.setRoles(Set.of(new Role(role, role)));
        return user;
    }
}
