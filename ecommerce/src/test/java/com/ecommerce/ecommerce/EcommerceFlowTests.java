package com.ecommerce.ecommerce;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EcommerceFlowTests {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void fullCustomerAndAdminFlow() throws Exception {
        // 1. Public catalog lists seeded products
        MvcResult catalogRes = mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode catalogJson = mapper.readTree(catalogRes.getResponse().getContentAsString());
        assertThat(catalogJson.get("content").size()).isGreaterThanOrEqualTo(10);
        long firstProductId = catalogJson.get("content").get(0).get("id").asLong();
        String firstSize = catalogJson.get("content").get(0).get("sizes").get(0).asText();
        String firstColor = catalogJson.get("content").get(0).get("colors").get(0).asText();

        // 2. Register a new customer
        String regBody = """
                {
                  "fullName": "Kabir Verma",
                  "email": "kabir@example.com",
                  "password": "Password123!",
                  "phone": "+91 9988776655"
                }
                """;
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(regBody))
                .andExpect(status().isCreated())
                .andReturn();
        String customerToken = mapper.readTree(regRes.getResponse().getContentAsString()).get("token").asText();
        assertThat(customerToken).isNotBlank();

        // 3. Customer cannot access Admin API
        mockMvc.perform(get("/api/admin/summary")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        // 4. Customer toggles wishlist & adds item to cart
        mockMvc.perform(post("/api/wishlist/" + firstProductId)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk());

        String cartBody = """
                {
                  "productId": %d,
                  "size": "%s",
                  "color": "%s",
                  "quantity": 1
                }
                """.formatted(firstProductId, firstSize, firstColor);
        mockMvc.perform(post("/api/cart/items")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cartBody))
                .andExpect(status().isOk());

        // 5. Customer adds address & places order
        String addrBody = """
                {
                  "fullName": "Kabir Verma",
                  "phone": "+91 9988776655",
                  "streetLine1": "12 Indiranagar 100ft Rd",
                  "city": "Bengaluru",
                  "state": "Karnataka",
                  "postalCode": "560038",
                  "country": "India",
                  "defaultAddress": true
                }
                """;
        MvcResult addrRes = mockMvc.perform(post("/api/addresses")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addrBody))
                .andExpect(status().isCreated())
                .andReturn();
        long addressId = mapper.readTree(addrRes.getResponse().getContentAsString()).get("id").asLong();

        String orderBody = """
                {
                  "addressId": %d,
                  "paymentMethod": "UPI",
                  "promoCode": "SLIKK10",
                  "transactionId": "SLK-UPI-TEST1234"
                }
                """.formatted(addressId);
        MvcResult orderRes = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode orderJson = mapper.readTree(orderRes.getResponse().getContentAsString());
        assertThat(orderJson.get("orderNumber").asText()).startsWith("SLK-");
        assertThat(orderJson.get("estimatedShippingDate").asText()).isNotBlank();
        assertThat(orderJson.get("estimatedDeliveryDate").asText()).isNotBlank();
        assertThat(orderJson.get("promoCode").asText()).isEqualTo("SLIKK10");
        assertThat(orderJson.get("payment").get("transactionId").asText()).isEqualTo("SLK-UPI-TEST1234");
        long orderId = orderJson.get("id").asLong();

        // Deleting address after order is placed should succeed cleanly
        mockMvc.perform(delete("/api/addresses/" + addressId)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isNoContent());

        // 6. Admin logs in, views summary, and updates order status
        String adminLogin = """
                {
                  "email": "admin@slikk.in",
                  "password": "Admin@123"
                }
                """;
        MvcResult adminLoginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(adminLogin))
                .andExpect(status().isOk())
                .andReturn();
        String adminToken = mapper.readTree(adminLoginRes.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(get("/api/admin/summary")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/admin/orders/" + orderId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SHIPPED\"}"))
                .andExpect(status().isOk());
    }
}

