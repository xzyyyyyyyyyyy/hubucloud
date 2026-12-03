package com.hubu.cloud.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hubu.cloud.entity.BlueCardNumber;

/**
 * 黑卡编号Repository
 */
@Repository
public interface BlueCardNumberRepository extends JpaRepository<BlueCardNumber, Long> {
    
    /**
     * 根据卡号查找黑卡记录
     */
    Optional<BlueCardNumber> findByCardNumber(String cardNumber);
    
    /**
     * 根据卡号和持卡人姓名查找有效的黑卡记录
     */
    @Query("SELECT b FROM BlueCardNumber b WHERE b.cardNumber = :cardNumber AND b.holderName = :holderName AND b.status = 1")
    Optional<BlueCardNumber> findByCardNumberAndHolderNameAndStatusValid(@Param("cardNumber") String cardNumber, @Param("holderName") String holderName);
    
    /**
     * 检查卡号是否存在且有效
     */
    boolean existsByCardNumberAndStatus(String cardNumber, Integer status);
}
