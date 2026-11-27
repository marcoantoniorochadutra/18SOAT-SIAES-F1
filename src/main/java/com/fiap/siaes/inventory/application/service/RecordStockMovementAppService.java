package com.fiap.siaes.inventory.application.service;

import com.fiap.siaes.inventory.application.usecase.RecordStockMovementUseCase;
import com.fiap.siaes.inventory.domain.event.StockMovedEvent;
import com.fiap.siaes.inventory.domain.model.StockMovement;
import com.fiap.siaes.inventory.domain.repository.StockMovementRepository;
import com.fiap.siaes.user.domain.model.User;
import com.fiap.siaes.user.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@Service
@RequiredArgsConstructor
public class RecordStockMovementAppService implements RecordStockMovementUseCase {

    private final StockMovementRepository stockMovementRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void execute(RecordStockMovementCommand command) {
        StockMovedEvent stockMovedEvent = this.populatePerformedByName(command.stockMovedEvent());

        this.stockMovementRepository.save(StockMovement.from(stockMovedEvent));
    }

    private StockMovedEvent populatePerformedByName(StockMovedEvent stockMovedEvent) {
        if (isNull(stockMovedEvent.performedByName()) && nonNull(stockMovedEvent.performedBy())) {
            String performedByName = this.getPerformedByName(stockMovedEvent);
            return stockMovedEvent.updatePerformedByName(performedByName);
        }

        return stockMovedEvent;
    }

    private String getPerformedByName(StockMovedEvent event) {
        return this.userRepository.findById(event.performedBy())
                .map(User::getName)
                .orElse(null);
    }
}
