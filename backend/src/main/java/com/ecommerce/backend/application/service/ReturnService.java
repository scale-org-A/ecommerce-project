package com.ecommerce.backend.application.service;

import com.ecommerce.backend.application.dto.request.ApproveReturnRequest;
import com.ecommerce.backend.domain.entity.Return;
import java.util.List;

public interface ReturnService {
    Return createReturn(Long orderId, Long userId, String reason);
    Return getReturnById(Long returnId, Long userId, String role);
    List<Return> getReturnsByUser(Long userId);
    List<Return> getReturnsByStore(Long storeId);
    Return approveReturn(Long returnId, Long storeId, ApproveReturnRequest request);
    Return rejectReturn(Long returnId, String notes, Long storeId);
}