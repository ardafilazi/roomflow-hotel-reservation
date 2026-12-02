package com.roomflow.domain.entities;

import com.roomflow.domain.valueobjects.Money;

/**
 * Immutable billing summary generated at check-out.
 * Holds the breakdown: base amount, service charges, discount applied, and total.
 */
public class Bill {

    private final String reservationId;
    private final Money  baseAmount;
    private final Money  serviceCharges;
    private final Money  discountAmount;
    private final Money  totalAmount;
    private final String rateStrategyUsed;
    private final String discountStrategyUsed;

    public Bill(String reservationId, Money baseAmount, Money serviceCharges,
                Money discountAmount, String rateStrategyUsed, String discountStrategyUsed) {
        this.reservationId        = reservationId;
        this.baseAmount           = baseAmount;
        this.serviceCharges       = serviceCharges;
        this.discountAmount       = discountAmount;
        this.rateStrategyUsed     = rateStrategyUsed;
        this.discountStrategyUsed = discountStrategyUsed;
        // Total = base + services - discount
        this.totalAmount = baseAmount.add(serviceCharges).subtract(discountAmount);
    }

    public String getReservationId()        { return reservationId;        }
    public Money  getBaseAmount()           { return baseAmount;           }
    public Money  getServiceCharges()       { return serviceCharges;       }
    public Money  getDiscountAmount()       { return discountAmount;       }
    public Money  getTotalAmount()          { return totalAmount;          }
    public String getRateStrategyUsed()     { return rateStrategyUsed;     }
    public String getDiscountStrategyUsed() { return discountStrategyUsed; }

    @Override
    public String toString() {
        return String.format(
            "\n╔══════════════════════════════════════╗" +
            "\n║           ROOMFLOW BILL              ║" +
            "\n╠══════════════════════════════════════╣" +
            "\n║ Reservation : %-22s ║" +
            "\n║ Rate Basis  : %-22s ║" +
            "\n║ Base Amount : %-22s ║" +
            "\n║ Services    : %-22s ║" +
            "\n║ Discount    : -%-21s ║" +
            "\n║ [%s] ║" +
            "\n╠══════════════════════════════════════╣" +
            "\n║ TOTAL       : %-22s ║" +
            "\n╚══════════════════════════════════════╝",
            reservationId,
            rateStrategyUsed,
            baseAmount,
            serviceCharges,
            discountAmount,
            discountStrategyUsed,
            totalAmount
        );
    }
}
