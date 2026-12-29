package com.ecommerce.backend.application.service.impl;

import com.ecommerce.backend.application.dto.request.ApproveReturnRequest;
import com.ecommerce.backend.application.exception.BadRequestException;
import com.ecommerce.backend.application.exception.ResourceNotFoundException;
import com.ecommerce.backend.application.exception.UnauthorizedException;
import com.ecommerce.backend.application.service.ActivityLogService;
import com.ecommerce.backend.application.service.ReturnService;
import com.ecommerce.backend.domain.entity.Order;
import com.ecommerce.backend.domain.entity.OrderItem;
import com.ecommerce.backend.domain.entity.Product;
import com.ecommerce.backend.domain.entity.Return;
import com.ecommerce.backend.domain.entity.User;
import com.ecommerce.backend.domain.enums.OrderStatus;
import com.ecommerce.backend.domain.enums.ReturnStatus;
import com.ecommerce.backend.infrastructure.repository.OrderRepository;
import com.ecommerce.backend.infrastructure.repository.ReturnRepository;
import com.ecommerce.backend.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReturnServiceImpl implements ReturnService {

    private final ReturnRepository returnRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;

    @Override
    public Return createReturn(Long orderId, Long userId, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sipariş bulunamadı: " + orderId));

        // Sadece kendi siparişi için iade talep edebilir
        if (!order.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Bu sipariş için iade talep edemezsiniz");
        }

        // Sadece teslim edilmiş siparişler iade edilebilir
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new BadRequestException("Sadece teslim edilmiş siparişler iade edilebilir");
        }

        // Aynı sipariş için zaten bekleyen iade var mı
        boolean alreadyExists = returnRepository.findByUserId(userId)
                .stream()
                .anyMatch(r -> r.getOrder().getId().equals(orderId)
                        && r.getStatus() == ReturnStatus.PENDING);
        if (alreadyExists) {
            throw new BadRequestException("Bu sipariş için zaten bekleyen bir iade talebiniz var");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı"));

        Return returnRequest = new Return();
        returnRequest.setOrder(order);
        returnRequest.setUser(user);
        returnRequest.setReason(reason);
        returnRequest.setStatus(ReturnStatus.PENDING);

        Return savedReturn = returnRepository.save(returnRequest);
        activityLogService.log("RETURN_REQUESTED", savedReturn.getUser().getEmail(), "INDIVIDUAL",
                "İade talebi oluşturuldu: Sipariş #" + savedReturn.getOrder().getId());
        return savedReturn;
    }

    @Override
    public Return getReturnById(Long returnId, Long userId, String role) {
        Return returnRequest = returnRepository.findById(returnId)
                .orElseThrow(() -> new ResourceNotFoundException("İade talebi bulunamadı: " + returnId));

        // AV-05 önlemi: ADMIN hepsini görebilir, diğerleri sadece kendisininkini
        if (!role.equals("ROLE_ADMIN") && !returnRequest.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Bu iade talebini görme yetkiniz yok");
        }

        return returnRequest;
    }

    @Override
    public List<Return> getReturnsByUser(Long userId) {
        return returnRepository.findByUserId(userId);
    }

    @Override
    public List<Return> getReturnsByStore(Long storeId) {
        return returnRepository.findByOrderStoreId(storeId);
    }

    @Override
    @Transactional
    public Return approveReturn(Long returnId, Long storeId, ApproveReturnRequest request) {
        Return returnRequest = returnRepository
                .findReturnByIdWithOrderItemsAndProducts(returnId)
                .orElseThrow(() -> new ResourceNotFoundException("İade talebi bulunamadı: " + returnId));

        // Sadece kendi mağazasının iadesini onaylayabilir
        if (!returnRequest.getOrder().getStore().getId().equals(storeId)) {
            throw new UnauthorizedException("Bu iade talebini onaylama yetkiniz yok");
        }

        if (returnRequest.getStatus() != ReturnStatus.PENDING) {
            throw new BadRequestException("Sadece beklemedeki iade talepleri onaylanabilir");
        }

        returnRequest.setStatus(ReturnStatus.APPROVED);
        for (OrderItem item : returnRequest.getOrder().getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
        }
        returnRequest.setRefundAmount(returnRequest.getOrder().getGrandTotal());
        if (request != null && request.getNotes() != null && !request.getNotes().isBlank()) {
            returnRequest.setNotes(request.getNotes().trim());
        }
        returnRequest.setResolvedAt(LocalDateTime.now());

        Return savedReturn = returnRepository.save(returnRequest);
        activityLogService.log("RETURN_APPROVED", savedReturn.getUser().getEmail(), "CORPORATE",
                "İade onaylandı: Sipariş #" + savedReturn.getOrder().getId());
        return savedReturn;
    }

    @Override
    public Return rejectReturn(Long returnId, String notes, Long storeId) {
        Return returnRequest = returnRepository.findById(returnId)
                .orElseThrow(() -> new ResourceNotFoundException("İade talebi bulunamadı: " + returnId));

        // Sadece kendi mağazasının iadesini reddedebilir
        if (!returnRequest.getOrder().getStore().getId().equals(storeId)) {
            throw new UnauthorizedException("Bu iade talebini reddetme yetkiniz yok");
        }

        if (returnRequest.getStatus() != ReturnStatus.PENDING) {
            throw new BadRequestException("Sadece beklemedeki iade talepleri reddedilebilir");
        }

        returnRequest.setStatus(ReturnStatus.REJECTED);
        returnRequest.setNotes(notes);
        returnRequest.setResolvedAt(LocalDateTime.now());

        Return savedReturn = returnRepository.save(returnRequest);
        activityLogService.log("RETURN_REJECTED", savedReturn.getUser().getEmail(), "CORPORATE",
                "İade reddedildi: Sipariş #" + savedReturn.getOrder().getId());
        return savedReturn;
    }
}