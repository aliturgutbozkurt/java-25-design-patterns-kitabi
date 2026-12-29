package com.jdp.creational.prototype;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Prototip Kayıt Defteri (Prototype Registry):
 * Maliyetli veya standart sözleşme şablonlarını bir kez hazırlar;
 * her yeni istekte sıfırdan oluşturmak yerine güvenli kopyasını verir.
 */
public final class TemplateRegistry {

    private final Map<String, ContractDocument> templates = new ConcurrentHashMap<>();

    public TemplateRegistry() {
        register("NDA", new ContractDocument(
                "Gizlilik Sözleşmesi (NDA)",
                new PartyInfo("Şablon Şirket A.Ş.", "0000000000"),
                List.of(
                        new Clause("M1", "Taraflar gizli bilgileri üçüncü kişilerle paylaşamaz.", true),
                        new Clause("M2", "Gizlilik yükümlülüğü sözleşme bitiminden sonra 5 yıl sürer.", true)
                ),
                Map.of("version", "2.0", "jurisdiction", "İstanbul")
        ));

        register("SERVICE", new ContractDocument(
                "Yazılım Hizmet Sözleşmesi",
                new PartyInfo("Şablon Müşteri Ltd.", "1111111111"),
                List.of(
                        new Clause("H1", "Hizmet kapsamı ekte belirtilen modülleri içerir.", true),
                        new Clause("H2", "Faturalar 15 iş günü içinde ödenir.", true)
                ),
                Map.of("version", "1.4", "currency", "TRY")
        ));
    }

    public void register(String key, ContractDocument prototype) {
        templates.put(key, prototype.copy());
    }

    public ContractDocument createFromTemplate(String key) {
        ContractDocument prototype = templates.get(key);
        if (prototype == null) {
            throw new IllegalArgumentException("Bilinmeyen şablon anahtarı: " + key);
        }
        return prototype.copy();
    }
}
