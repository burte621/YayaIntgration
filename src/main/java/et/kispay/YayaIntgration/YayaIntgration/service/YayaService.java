package et.kispay.YayaIntgration.YayaIntgration.service;


import et.kispay.YayaIntgration.YayaIntgration.dto.PaymentIntentRequestDTO;
import et.kispay.YayaIntgration.YayaIntgration.dto.PaymentIntentResponseDTO;
import et.kispay.YayaIntgration.YayaIntgration.entity.Payment;
import et.kispay.YayaIntgration.YayaIntgration.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;
@Service
public class YayaService {

    @Value("${yaya.sandbox.url}")
    private String baseUrl;

    @Value("${yaya.client.id}")
    private String clientId;

    @Value("${yaya.client.secret}")
    private String clientSecret;

    private final PaymentRepository paymentRepository;

    public YayaService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    private WebClient webClient() {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    // 1️⃣ Get access token
    public Mono<String> getAccessToken() {
        Map<String, String> body = Map.of(
                "client_id", clientId,
                "client_secret", clientSecret,
                "grant_type", "client_credentials"
        );

        return webClient()
                .post()
                .uri("/api/auth/token")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .map(map -> (String) map.get("access_token"));
    }

    // 2️⃣ Create payment intent
    public Mono<PaymentIntentResponseDTO> createPaymentIntent(PaymentIntentRequestDTO requestDTO, String accessToken) {
        return webClient()
                .post()
                .uri("/api/payment-intent")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .bodyValue(requestDTO)
                .retrieve()
                .bodyToMono(Map.class)
                .map(responseMap -> {
                    // Map API response to DTO
                    Map data = (Map) responseMap.get("data");

                    PaymentIntentResponseDTO dto = new PaymentIntentResponseDTO();
                    dto.setPaymentReference((String) data.get("paymentReference"));
                    dto.setPaymentLink((String) data.get("paymentLink"));
                    dto.setAmount((Integer) data.get("amount"));
                    dto.setStatus((String) data.get("status"));
                    dto.setBankBic((String) data.get("bankBic"));
                    dto.setBankAccount((String) data.get("bankAccount"));

                    Map meta = (Map) data.get("metaData");
                    if (meta != null) {
                        dto.setMetaData(new et.kispay.YayaIntgration.YayaIntgration.dto.MetaDataDTO());
                        dto.getMetaData().setCustomerId((String) meta.get("customer_id"));
                        dto.getMetaData().setCustomerName((String) meta.get("customer_name"));
                        dto.getMetaData().setCustomerPhone((String) meta.get("customer_phone"));
                    }

                    // Save to DB
                    Payment payment = new Payment();
                    payment.setPaymentReference(dto.getPaymentReference());
                    payment.setPaymentLink(dto.getPaymentLink());
                    payment.setAmount(dto.getAmount());
                    payment.setStatus(dto.getStatus());
                    payment.setBankBic(dto.getBankBic());
                    payment.setBankAccount(dto.getBankAccount());
                    if (dto.getMetaData() != null) {
                        payment.setCustomerId(dto.getMetaData().getCustomerId());
                        payment.setCustomerName(dto.getMetaData().getCustomerName());
                        payment.setCustomerPhone(dto.getMetaData().getCustomerPhone());
                    }
                    payment.setCreatedAt(LocalDateTime.now());
                    payment.setUpdatedAt(LocalDateTime.now());
                    paymentRepository.save(payment);

                    return dto;
                });
    }
}