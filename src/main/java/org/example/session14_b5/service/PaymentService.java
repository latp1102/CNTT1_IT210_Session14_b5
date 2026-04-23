package org.example.session14_b5.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PaymentService {
    @Autowired
    private WalletDAO walletDAO;
    @Autowired
    private ProductDAO productDAO;
    @Transactional(rollbackFor = Exception.class)
    public void checkout(Long walletId, Map<Long, Integer> cart) {
        Wallet wallet = walletDAO.find(walletId);
        double total = calculateTotal(cart);
        if (wallet.getBalance() < total) {
            throw new RuntimeException("Số dư không đủ thanh toán");
        }
        wallet.setBalance(wallet.getBalance() - total);
        walletDAO.update(wallet);
        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            updateVendorAndStock(entry.getKey(), entry.getValue());
        }
    }
    private void updateVendorAndStock(Long productId, int qty) {
        Product p = productDAO.find(productId);
        if (p.getStock() < qty) {
            throw new RuntimeException("Sản phẩm mã " + productId + " đã hết hàng");
        }
        p.setStock(p.getStock() - qty);
        productDAO.update(p);
        Vendor v = vendorDAO.find(p.getVendorId());
        v.setBalance(v.getBalance() + (p.getPrice() * qty));
        vendorDAO.update(v);
    }
}