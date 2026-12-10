package com.fiap.siaes.inventory.application.service;

import com.fiap.siaes.inventory.application.usecase.RecordStockMovementUseCase.RecordStockMovementCommand;
import com.fiap.siaes.inventory.domain.model.StockMovement;
import com.fiap.siaes.inventory.domain.repository.StockMovementRepository;
import com.fiap.siaes.user.domain.model.User;
import com.fiap.siaes.user.domain.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.fiap.siaes.inventory.InventoryTestFactory.createStockMovedEvent;
import static com.fiap.siaes.user.UserTestFactory.createUser;
import static com.fiap.siaes.utils.TestUtils.captureSave;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UnitTest - App Service - Record Stock Movement")
class RecordStockMovementAppServiceTest {

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RecordStockMovementAppService recordStockMovementAppService;

    @Test
    @DisplayName("Deve gravar a movimentação de estoque a partir do evento recebido")
    void shouldRecordStockMovementFromEvent() {
        var event = createStockMovedEvent();

        this.recordStockMovementAppService.execute(RecordStockMovementCommand.of(event));

        StockMovement savedMovement = captureSave(this.stockMovementRepository, StockMovement.class);

        assertNotNull(savedMovement.getId());
        assertEquals(event.suppliesId(), savedMovement.getSuppliesId());
        assertEquals(event.type(), savedMovement.getType());
        assertEquals(event.quantity(), savedMovement.getQuantity());
        assertEquals(event.stockAfter(), savedMovement.getStockAfter());
        assertEquals(event.reservedAfter(), savedMovement.getReservedAfter());
        assertEquals(event.reason(), savedMovement.getReason());
        assertEquals(event.referenceId(), savedMovement.getReferenceId());
        assertEquals(event.performedBy(), savedMovement.getPerformedBy());
        assertEquals(event.performedByName(), savedMovement.getPerformedByName());
        assertEquals(event.occurredAt(), savedMovement.getOccurredAt());
        verify(this.userRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Deve gravar o nome de quem movimentou quando o evento traz só o id do usuário")
    void shouldRecordPerformedByNameFromUserWhenEventHasOnlyTheId() {
        User user = createUser();
        var event = createStockMovedEvent().toBuilder()
                .performedBy(user.getId())
                .performedByName(null)
                .build();
        when(this.userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        this.recordStockMovementAppService.execute(RecordStockMovementCommand.of(event));

        StockMovement savedMovement = captureSave(this.stockMovementRepository, StockMovement.class);

        assertEquals(user.getId(), savedMovement.getPerformedBy());
        assertEquals(user.getName(), savedMovement.getPerformedByName());
    }

    @Test
    @DisplayName("Deve gravar a movimentação sem nome quando o usuário não existe mais")
    void shouldRecordWithoutPerformedByNameWhenUserIsNotFound() {
        var event = createStockMovedEvent().toBuilder().performedByName(null).build();
        when(this.userRepository.findById(event.performedBy())).thenReturn(Optional.empty());

        this.recordStockMovementAppService.execute(RecordStockMovementCommand.of(event));

        StockMovement savedMovement = captureSave(this.stockMovementRepository, StockMovement.class);

        assertEquals(event.performedBy(), savedMovement.getPerformedBy());
        assertNull(savedMovement.getPerformedByName());
    }
}
