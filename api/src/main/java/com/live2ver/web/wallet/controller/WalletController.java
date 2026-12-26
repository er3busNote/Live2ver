package com.live2ver.web.wallet.controller;

import com.live2ver.web.common.response.ApiResponse;
import com.live2ver.web.common.security.SecurityUtils;
import com.live2ver.web.wallet.domain.Wallet;
import com.live2ver.web.wallet.domain.WalletLedger;
import com.live2ver.web.wallet.enums.CurrencyType;
import com.live2ver.web.wallet.service.WalletService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wallet")
public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public ApiResponse<List<Wallet>> getMyWallets() {
        Long memberId = SecurityUtils.getCurrentMemberId();
        walletService.getOrCreateWallet(memberId, CurrencyType.COIN);
        return ApiResponse.ok(walletService.getWallets(memberId));
    }

    @GetMapping("/ledger")
    public ApiResponse<List<WalletLedger>> getMyLedger(@RequestParam(defaultValue = "50") int limit) {
        return ApiResponse.ok(walletService.getLedger(SecurityUtils.getCurrentMemberId(), limit));
    }
}
