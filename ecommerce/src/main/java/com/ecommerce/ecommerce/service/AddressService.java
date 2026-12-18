package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.dto.OrderDtos.AddressDto;
import com.ecommerce.ecommerce.dto.OrderDtos.AddressRequest;
import com.ecommerce.ecommerce.entity.Address;
import com.ecommerce.ecommerce.entity.User;
import com.ecommerce.ecommerce.exception.ApiException;
import com.ecommerce.ecommerce.repository.AddressRepository;
import com.ecommerce.ecommerce.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;
    private final AuthService authService;

    public AddressService(AddressRepository addressRepository, OrderRepository orderRepository, AuthService authService) {
        this.addressRepository = addressRepository;
        this.orderRepository = orderRepository;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public List<AddressDto> getMyAddresses(String email) {
        User user = authService.getByEmail(email);
        return addressRepository.findByUserIdOrderByDefaultAddressDescIdDesc(user.getId())
                .stream().map(DtoMapper::toAddressDto).toList();
    }

    @Transactional
    public AddressDto createAddress(String email, AddressRequest request) {
        User user = authService.getByEmail(email);
        List<Address> existing = addressRepository.findByUserIdOrderByDefaultAddressDescIdDesc(user.getId());
        boolean makeDefault = request.defaultAddress() || existing.isEmpty();

        if (makeDefault) {
            existing.forEach(a -> a.setDefaultAddress(false));
            addressRepository.saveAll(existing);
        }

        Address address = new Address();
        address.setUser(user);
        address.setFullName(request.fullName().trim());
        address.setPhone(request.phone().trim());
        address.setStreetLine1(request.streetLine1().trim());
        address.setStreetLine2(request.streetLine2() != null ? request.streetLine2().trim() : null);
        address.setCity(request.city().trim());
        address.setState(request.state().trim());
        address.setPostalCode(request.postalCode().trim());
        address.setCountry((request.country() != null && !request.country().isBlank()) ? request.country().trim() : "India");
        address.setDefaultAddress(makeDefault);

        return DtoMapper.toAddressDto(addressRepository.save(address));
    }

    @Transactional
    public void deleteAddress(String email, Long addressId) {
        User user = authService.getByEmail(email);
        Address address = addressRepository.findByIdAndUserId(addressId, user.getId())
                .orElseThrow(() -> ApiException.notFound("Address not found"));
        orderRepository.clearShippingAddress(addressId);
        addressRepository.delete(address);
    }
}

