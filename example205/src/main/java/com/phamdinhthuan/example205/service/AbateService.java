package com.phamdinhthuan.example205.service;

import com.phamdinhthuan.example205.dto.AbateDTO;
import com.phamdinhthuan.example205.Entity.Abate;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

public interface AbateService {
    Abate saveAbate(AbateDTO dto);

    List<Abate> getAllAbates();

    Abate getAbateById(Long id);

    void deleteAbate(Long id);

    List<Abate> getAbatesByUserIdAndStatus(Long userId, int status);

    boolean updateAbateStatus(Long id, int fromStatus, int toStatus);

    Abate findByTxnRef(String txnRef);

    void updateAbate(Abate abate);
    
    ByteArrayInputStream exportAbatesToExcel() throws IOException ;

}
