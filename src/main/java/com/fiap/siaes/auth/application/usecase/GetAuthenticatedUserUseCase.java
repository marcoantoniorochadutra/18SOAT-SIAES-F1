package com.fiap.siaes.auth.application.usecase;

import com.fiap.siaes.auth.application.dto.AuthenticatedUser;
import com.fiap.siaes.user.application.dto.UserResponse;

public interface GetAuthenticatedUserUseCase {

    UserResponse execute(GetAuthenticatedUserCommand command);

    record GetAuthenticatedUserCommand(AuthenticatedUser authenticatedUser) {
        public static GetAuthenticatedUserCommand of(AuthenticatedUser authenticatedUser) {
            return new GetAuthenticatedUserCommand(authenticatedUser);
        }
    }
}
