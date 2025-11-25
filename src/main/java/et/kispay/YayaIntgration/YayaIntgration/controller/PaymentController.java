package et.kispay.YayaIntgration.YayaIntgration.controller;

import et.kispay.YayaIntgration.YayaIntgration.dto.PaymentIntentRequestDTO;
import et.kispay.YayaIntgration.YayaIntgration.dto.PaymentIntentResponseDTO;
import et.kispay.YayaIntgration.YayaIntgration.service.YayaService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final YayaService yayaService;

    public PaymentController(YayaService yayaService) {
        this.yayaService = yayaService;
    }

    // 1️⃣ Create payment intent
    @PostMapping("/create")
    public Mono<PaymentIntentResponseDTO> createPayment(@RequestBody PaymentIntentRequestDTO requestDTO) {
        return yayaService.getAccessToken()
                .flatMap(token -> yayaService.createPaymentIntent(requestDTO, token));
    }

    // 2️⃣ Callback endpoint
    @PostMapping("/callback")
    public void handleCallback(@RequestBody Map<String, Object> payload) {
        System.out.println("Received callback: " + payload);
        // TODO: verify signature and update payment status in DB
    }
}