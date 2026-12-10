package com.fiap.siaes.auth.application.service;

import com.fiap.siaes.auth.application.dto.AuthenticatedUser;
import com.fiap.siaes.auth.application.usecase.GetAuthenticatedUserUseCase.GetAuthenticatedUserCommand;
import com.fiap.siaes.auth.domain.exception.InvalidTokenException;
import com.fiap.siaes.customer.application.dto.CustomerReferenceResponse;
import com.fiap.siaes.customer.domain.model.Customer;
import com.fiap.siaes.customer.domain.repository.CustomerRepository;
import com.fiap.siaes.user.application.dto.UserResponse;
import com.fiap.siaes.user.domain.model.User;
import com.fiap.siaes.user.domain.model.enums.UserRole;
import com.fiap.siaes.user.domain.model.vo.Password;
import com.fiap.siaes.user.domain.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.fiap.siaes.customer.CustomerTestFactory.createCustomer;
import static com.fiap.siaes.user.UserTestFactory.createUser;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UnitTest - App Service - Get Authenticated User")
class GetAuthenticatedUserAppServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private GetAuthenticatedUserAppService getAuthenticatedUserAppService;

    @Test
    @DisplayName("Deve retornar o usuário da oficina sem cliente vinculado")
    void shouldReturnWorkshopUserWithoutCustomer() {
        User user = createUser();
        when(this.userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        var cmd = commandFor(user);

        UserResponse response = this.getAuthenticatedUserAppService.execute(cmd);

        assertEquals(user.getId(), response.id());
        assertEquals(user.getName(), response.name());
        assertEquals(user.getEmail(), response.email());
        assertEquals(UserRole.MANAGER, response.role());
        assertNull(response.customer());
        verifyNoInteractions(this.customerRepository);
    }

    @Test
    @DisplayName("Deve retornar o usuário CUSTOMER com a referência do cliente vinculado")
    void shouldReturnCustomerUserWithCustomerReference() {
        Customer customer = createCustomer();
        User user = createUser(UserRole.CUSTOMER, customer.getId(), Password.fromHash("hashed-password"));
        when(this.userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(this.customerRepository.findByIdOrThrowNotFound(customer.getId())).thenReturn(customer);

        var cmd = commandFor(user);

        UserResponse response = this.getAuthenticatedUserAppService.execute(cmd);

        assertEquals(UserRole.CUSTOMER, response.role());
        assertEquals(CustomerReferenceResponse.of(customer.getId(), customer.getName()), response.customer());
    }

    @Test
    @DisplayName("Deve recusar o token quando o usuário não existe mais")
    void shouldRejectTokenWhenUserNoLongerExists() {
        User user = createUser();
        when(this.userRepository.findById(user.getId())).thenReturn(Optional.empty());

        var cmd = commandFor(user);

        assertThrows(InvalidTokenException.class, () -> this.getAuthenticatedUserAppService.execute(cmd));
        verifyNoInteractions(this.customerRepository);
    }

    private static GetAuthenticatedUserCommand commandFor(User user) {
        return GetAuthenticatedUserCommand.of(AuthenticatedUser.of(user.getId(), user.getCustomerId(), user.getEmail(), user.getRole()));
    }
}
