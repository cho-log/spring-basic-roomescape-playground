package roomescape.auth;

public record LoginMember(Long id, String name, String email, String role) {
    private static final String ADMIN_ROLE = "ADMIN";

    public boolean isAdmin() {
        return ADMIN_ROLE.equals(role);
    }
}
