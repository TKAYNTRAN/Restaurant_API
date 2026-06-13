package com.tkayn.restaurant.service;

import com.tkayn.restaurant.dto.preorder.PreorderItemRequest;
import com.tkayn.restaurant.dto.preorder.PreorderRequest;
import com.tkayn.restaurant.dto.preorder.PreorderResponse;
import com.tkayn.restaurant.dto.preorder.PreorderItemResponse;
import com.tkayn.restaurant.entity.Combo;
import com.tkayn.restaurant.entity.MenuItem;
import com.tkayn.restaurant.entity.Preorder;
import com.tkayn.restaurant.entity.PreorderItem;
import com.tkayn.restaurant.entity.Reservation;
import com.tkayn.restaurant.enums.PreorderStatus;
import com.tkayn.restaurant.enums.ReservationStatus;
import com.tkayn.restaurant.exception.BusinessException;
import com.tkayn.restaurant.exception.ResourceNotFoundException;
import com.tkayn.restaurant.repository.ComboRepository;
import com.tkayn.restaurant.repository.MenuItemRepository;
import com.tkayn.restaurant.repository.PreorderRepository;
import com.tkayn.restaurant.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PreorderService {

    private final PreorderRepository preorderRepository;
    private final ReservationRepository reservationRepository;
    private final MenuItemRepository menuItemRepository;
    private final ComboRepository comboRepository;

    @Transactional
    public PreorderResponse createPreorder(PreorderRequest request, Long customerId) {
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", request.getReservationId()));

        // Check ownership
        if (!reservation.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized access", "ACCESS_DENIED");
        }

        // Check if reservation allows preorder
        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
            reservation.getStatus() == ReservationStatus.NO_SHOW) {
            throw new BusinessException("Cannot preorder for this reservation", "PREORDER_NOT_ALLOWED");
        }

        // Check if preorder already exists
        if (preorderRepository.findByReservationId(request.getReservationId()).isPresent()) {
            throw new BusinessException("Preorder already exists for this reservation", "PREORDER_EXISTS");
        }

        // Calculate total and create items
        BigDecimal totalAmount = BigDecimal.ZERO;
        Preorder preorder = Preorder.builder()
                .reservation(reservation)
                .status(PreorderStatus.PENDING)
                .notes(request.getNotes())
                .totalAmount(BigDecimal.ZERO)
                .items(new ArrayList<>())
                .build();

        Preorder savedPreorder = preorderRepository.save(preorder);

        // Process items
        for (PreorderItemRequest itemRequest : request.getItems()) {
            PreorderItem item = createPreorderItem(itemRequest, savedPreorder);
            savedPreorder.getItems().add(item);
            totalAmount = totalAmount.add(item.getSubtotal());
        }

        savedPreorder.setTotalAmount(totalAmount);
        preorderRepository.save(savedPreorder);

        log.info("Created preorder: {} for reservation: {}", savedPreorder.getId(), request.getReservationId());
        return mapToResponse(savedPreorder);
    }

    private PreorderItem createPreorderItem(PreorderItemRequest request, Preorder preorder) {
        if (request.getMenuItemId() == null && request.getComboId() == null) {
            throw new BusinessException("Either menuItemId or comboId must be provided", "INVALID_ITEM");
        }

        MenuItem menuItem = null;
        Combo combo = null;
        BigDecimal unitPrice;

        if (request.getMenuItemId() != null) {
            menuItem = menuItemRepository.findById(request.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("MenuItem", "id", request.getMenuItemId()));
            unitPrice = menuItem.getBasePrice();
        } else {
            combo = comboRepository.findById(request.getComboId())
                    .orElseThrow(() -> new ResourceNotFoundException("Combo", "id", request.getComboId()));
            unitPrice = combo.getPrice();
        }

        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(request.getQuantity()));

        return PreorderItem.builder()
                .preorder(preorder)
                .menuItem(menuItem)
                .combo(combo)
                .quantity(request.getQuantity())
                .unitPrice(unitPrice)
                .subtotal(subtotal)
                .specialInstructions(request.getSpecialInstructions())
                .build();
    }

    @Transactional(readOnly = true)
    public PreorderResponse getPreorderById(Long id) {
        Preorder preorder = preorderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Preorder", "id", id));
        return mapToResponse(preorder);
    }

    @Transactional(readOnly = true)
    public PreorderResponse getPreorderByReservation(Long reservationId) {
        Preorder preorder = preorderRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Preorder", "reservationId", reservationId));
        return mapToResponse(preorder);
    }

    @Transactional(readOnly = true)
    public List<PreorderResponse> getAllPreorders() {
        return preorderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PreorderResponse> getPreordersByStatus(PreorderStatus status) {
        return preorderRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PreorderResponse updatePreorderStatus(Long id, PreorderStatus status) {
        Preorder preorder = preorderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Preorder", "id", id));

        preorder.setStatus(status);
        Preorder updated = preorderRepository.save(preorder);
        log.info("Updated preorder {} status to: {}", id, status);

        return mapToResponse(updated);
    }

    private PreorderResponse mapToResponse(Preorder preorder) {
        PreorderResponse response = new PreorderResponse();
        response.setId(preorder.getId());
        response.setReservationId(preorder.getReservation().getId());
        response.setTotalAmount(preorder.getTotalAmount());
        response.setStatus(preorder.getStatus());
        response.setNotes(preorder.getNotes());
        response.setCreatedAt(preorder.getCreatedAt());
        if (preorder.getItems() != null) {
            response.setItems(preorder.getItems().stream()
                    .map(this::mapItemToResponse)
                    .collect(Collectors.toList()));
        }
        return response;
    }

    private PreorderItemResponse mapItemToResponse(PreorderItem item) {
        PreorderItemResponse response = new PreorderItemResponse();
        response.setId(item.getId());
        response.setMenuItemId(item.getMenuItem() != null ? item.getMenuItem().getId() : null);
        response.setMenuItemName(item.getMenuItem() != null ? item.getMenuItem().getName() : null);
        response.setComboId(item.getCombo() != null ? item.getCombo().getId() : null);
        response.setComboName(item.getCombo() != null ? item.getCombo().getName() : null);
        response.setQuantity(item.getQuantity());
        response.setUnitPrice(item.getUnitPrice());
        response.setSubtotal(item.getSubtotal());
        response.setSpecialInstructions(item.getSpecialInstructions());
        return response;
    }
}
