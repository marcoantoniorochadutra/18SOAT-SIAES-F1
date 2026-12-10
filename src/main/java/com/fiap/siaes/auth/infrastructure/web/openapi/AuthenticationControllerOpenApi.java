package com.fiap.siaes.auth.infrastructure.web.openapi;

import com.fiap.siaes.auth.application.dto.AuthenticatedUser;
import com.fiap.siaes.auth.application.usecase.AuthenticateUserUseCase.AuthenticateUserCommand;
import com.fiap.siaes.auth.application.usecase.AuthenticateUserUseCase.AuthenticationWrapper;
import com.fiap.siaes.auth.application.usecase.RefreshAuthenticationUseCase.RefreshAuthenticationCommand;
import com.fiap.siaes.user.application.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Auth", description = "auth.tag.description")
public interface AuthenticationControllerOpenApi {

    @Operation(summary = "auth.login.summary", description = "auth.login.description", method = "POST",
               responses = {
                     @ApiResponse(responseCode = "200", description = "auth.login.response.success"),
                     @ApiResponse(responseCode = "401", description = "auth.login.response.unauthorized"),
                     @ApiResponse(responseCode = "404", description = "auth.login.response.notfound"),
    })
    AuthenticationWrapper login(AuthenticateUserCommand command);

    @Operation(summary = "auth.refresh.summary", description = "auth.refresh.description", method = "POST",
               responses = {
                     @ApiResponse(responseCode = "200", description = "auth.refresh.response.success"),
                     @ApiResponse(responseCode = "400", description = "auth.refresh.response.badrequest"),
                     @ApiResponse(responseCode = "401", description = "auth.refresh.response.unauthorized"),
    })
    AuthenticationWrapper refresh(RefreshAuthenticationCommand command);

    @Operation(summary = "auth.me.summary", description = "auth.me.description", method = "GET",
               responses = {
                     @ApiResponse(responseCode = "200", description = "auth.me.response.success"),
                     @ApiResponse(responseCode = "401", description = "auth.me.response.unauthorized"),
    })
    UserResponse me(AuthenticatedUser authenticatedUser);

    @Operation(summary = "auth.logout.summary", description = "auth.logout.description", method = "POST",
               responses = {
                     @ApiResponse(responseCode = "200", description = "auth.logout.response.success"),
                     @ApiResponse(responseCode = "400", description = "auth.logout.response.badrequest"),
    })
    void logout(String authorizationHeader, AuthenticatedUser authenticatedUser);

}
