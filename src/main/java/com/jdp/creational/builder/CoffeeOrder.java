package com.jdp.creational.builder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Değişmez (immutable) Java 25 Record + Akıcı Builder (Fluent Builder) birleşimi.
 * Tüm iş kuralları ve savunmacı kopyalamalar compact constructor içinde garanti edilir.
 */
public record CoffeeOrder(
        String drinkName,
        CoffeeSize size,
        MilkType milk,
        int extraShots,
        boolean iced,
        boolean decaf,
        List<String> syrups,
        String customerNote
) {
    public CoffeeOrder {
        if (drinkName == null || drinkName.isBlank()) {
            throw new IllegalArgumentException("İçecek adı boş olamaz");
        }
        Objects.requireNonNull(size, "Boyut seçilmelidir");
        Objects.requireNonNull(milk, "Süt tipi null olamaz");
        if (extraShots < 0 || extraShots > 4) {
            throw new IllegalArgumentException("Ekstra shot 0 ile 4 arasında olmalıdır");
        }
        syrups = syrups == null ? List.of() : List.copyOf(syrups);
        customerNote = customerNote == null ? "" : customerNote.trim();
    }

    public static Builder builder(String drinkName) {
        return new Builder(drinkName);
    }

    public double calculatePriceTry() {
        double base = switch (size) {
            case SMALL -> 95.0;
            case MEDIUM -> 115.0;
            case LARGE -> 135.0;
        };
        double milkExtra = (milk == MilkType.OAT || milk == MilkType.ALMOND) ? 20.0 : 0.0;
        double shotExtra = extraShots * 25.0;
        double syrupExtra = syrups.size() * 15.0;
        return base + milkExtra + shotExtra + syrupExtra;
    }

    public static final class Builder {
        private final String drinkName;
        private CoffeeSize size = CoffeeSize.MEDIUM;
        private MilkType milk = MilkType.WHOLE;
        private int extraShots = 0;
        private boolean iced = false;
        private boolean decaf = false;
        private final List<String> syrups = new ArrayList<>();
        private String customerNote = "";

        private Builder(String drinkName) {
            if (drinkName == null || drinkName.isBlank()) {
                throw new IllegalArgumentException("İçecek adı boş olamaz");
            }
            this.drinkName = drinkName;
        }

        public Builder size(CoffeeSize size) {
            this.size = Objects.requireNonNull(size, "Boyut null olamaz");
            return this;
        }

        public Builder milk(MilkType milk) {
            this.milk = Objects.requireNonNull(milk, "Süt tipi null olamaz");
            return this;
        }

        public Builder extraShots(int extraShots) {
            this.extraShots = extraShots;
            return this;
        }

        public Builder iced(boolean iced) {
            this.iced = iced;
            return this;
        }

        public Builder decaf(boolean decaf) {
            this.decaf = decaf;
            return this;
        }

        public Builder addSyrup(String syrup) {
            if (syrup != null && !syrup.isBlank()) {
                this.syrups.add(syrup.trim());
            }
            return this;
        }

        public Builder customerNote(String customerNote) {
            this.customerNote = customerNote;
            return this;
        }

        public CoffeeOrder build() {
            return new CoffeeOrder(
                    drinkName,
                    size,
                    milk,
                    extraShots,
                    iced,
                    decaf,
                    syrups,
                    customerNote
            );
        }
    }
}
