package com.pinpype.batman.models.projectors;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.pinpype.batman.exceptions.HttpException;
import com.pinpype.batman.models.RoleAccessor;
import com.pinpype.batman.models.SubscriptionTracking;
import com.pinpype.batman.models.SubscriptionTrackingStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class CheckPointProjector {

    private Long userId;

    private UserProjector user = new UserProjector();

    private UserProjector getUser() {
        return this.user;
    }

    public Boolean getIsActive() {
        return this.user.getIsActive();
    }

    public Long getId() {
        return this.user.getId();
    }

    public String getUsername() {
        return this.user.getUsername();
    }

    public Set<SubscriptionTrackingProjector> getSubscriptionTrackings(){
        return this.getUser().getSubscriptionTrackings();
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    public LocalDateTime getCreatedAt() {
        return this.user.getCreatedAt();
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    public LocalDateTime getUpdatedAt() {
        return this.user.getUpdatedAt();
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    public LocalDateTime getLastLogin() {
        return this.user.getLastLogin();
    }

    public List<String> getRoleNames() {
        return this.user.getRoles().stream().map(v -> v.getName().toUpperCase()).collect(Collectors.toList());
    }

    public Boolean getIsSuperadmin() {
        return this.getRoleNames().contains(RoleAccessor.SUPERADMIN);
    }

    public SubscriptionTrackingProjector getIsActiveSubscriptionTracking(Long activeSubscriptionTrackingId)
            throws Exception {
        try {
            LocalDateTime now = LocalDateTime.now();

            Optional<SubscriptionTrackingProjector> activeSubscriptionTrackingOptional = this.user
                    .getSubscriptionTrackings().stream().filter(v -> v.getId().equals(activeSubscriptionTrackingId))
                    .findFirst();

            if (!activeSubscriptionTrackingOptional.isPresent()) {
                throw new HttpException("Payment required", HttpStatus.PAYMENT_REQUIRED);
            }

            SubscriptionTrackingProjector activeSubscriptionTracking = activeSubscriptionTrackingOptional.get();

            if (!(activeSubscriptionTracking.getStatus() == SubscriptionTrackingStatus.ACTIVE
                    && now.isAfter(activeSubscriptionTracking.getStartDate())
                    && now.isBefore(activeSubscriptionTracking.getEndDate()))) {
                throw new HttpException("Your subscription has expired", HttpStatus.PAYMENT_REQUIRED);
            }

            return activeSubscriptionTracking;

        } catch (Exception e) {
            throw e;
        }
    }

    public Set<ShopProjector> getIsActiveShops(Long activeSubscriptionTrackingId, Set<Long> activeShopIds)
            throws Exception {
        try {

            Set<ShopProjector> activeShops = this.getIsActiveSubscriptionTracking(activeSubscriptionTrackingId)
                    .getShops().stream()
                    .filter(v -> activeShopIds.contains(v.getId()))
                    .collect(Collectors.toSet());
            ;

            if (activeShopIds != null && activeShops.size() == 0) {
                throw new HttpException("Your Shop doesn't exist", HttpStatus.NOT_FOUND);
            }

            return activeShops;

        } catch (Exception e) {
            throw e;
        }
    }

    public Set<ShopProjector> getIsActiveShop(Long activeSubscriptionTrackingId, Long activeShopId)
            throws Exception {
        try {

            Set<ShopProjector> activeShop = this.getIsActiveSubscriptionTracking(activeSubscriptionTrackingId)
                    .getShops().stream()
                    .filter(v -> activeShopId.equals(v.getId()))
                    .collect(Collectors.toSet());
            ;

            if (activeShopId != null && activeShop.size() == 0) {
                throw new HttpException("Your Shop doesn't exist", HttpStatus.NOT_FOUND);
            }

            return activeShop;

        } catch (Exception e) {
            throw e;
        }
    }

}
