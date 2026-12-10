package com.fiap.siaes.auth.application.service;

import com.fiap.siaes.auth.application.usecase.GetAuthenticatedUserUseCase;
import com.fiap.siaes.auth.domain.exception.InvalidTokenException;
import com.fiap.siaes.customer.application.dto.CustomerReferenceResponse;
import com.fiap.siaes.customer.domain.repository.CustomerRepository;
import com.fiap.siaes.user.application.dto.UserResponse;
import com.fiap.siaes.user.domain.model.User;
import com.fiap.siaes.user.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static java.util.Objects.isNull;

@Service
@RequiredArgsConstructor
public class GetAuthenticatedUserAppService implements GetAuthenticatedUserUseCase {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED, readOnly = true)
    public UserResponse execute(GetAuthenticatedUserCommand command) {
        User user = this.userRepository.findById(command.authenticatedUser().id())
                .orElseThrow(InvalidTokenException::new);

        return UserResponse.from(user, this.resolveCustomer(user));
    }

    private CustomerReferenceResponse resolveCustomer(User user) {
        if (isNull(user.getCustomerId())) {
            return null;
        }

        return CustomerReferenceResponse.from(this.customerRepository.findByIdOrThrowNotFound(user.getCustomerId()));
    }
}
