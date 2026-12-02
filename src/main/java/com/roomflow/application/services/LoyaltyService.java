package com.roomflow.application.services;

import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.pricing.*;
import com.roomflow.domain.valueobjects.LoyaltyTier;

/**
 * Maps a Guest's loyalty tier to the appropriate DiscountStrategy.
 *
 * SRP: This class has one job — tier-to-strategy mapping.
 * BillingService doesn't inspect LoyaltyTier enum directly;
 * it asks LoyaltyService for the strategy. OCP preserved:
 * adding a new tier = new DiscountStrategy class + one line here.
 */
public class LoyaltyService {

    public DiscountStrategy getDiscountStrategy(Guest guest) {
        LoyaltyTier tier = guest.getLoyaltyTier();
        switch (tier) {
            case SILVER:   return new SilverDiscount();
            case GOLD:     return new GoldDiscount();
            case PLATINUM: return new PlatinumDiscount();
            default:       return new NoDiscount();
        }
    }
}
