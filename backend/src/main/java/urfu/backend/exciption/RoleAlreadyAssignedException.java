package urfu.backend.exciption;

import urfu.backend.models.UserRole;

public class RoleAlreadyAssignedException extends BusinessException {
    public RoleAlreadyAssignedException(UserRole currentRole) {
        super("Роль уже назначена (%s), изменить её нельзя".formatted(currentRole), "ROLE_ALREADY_ASSIGNED");
    }
}
