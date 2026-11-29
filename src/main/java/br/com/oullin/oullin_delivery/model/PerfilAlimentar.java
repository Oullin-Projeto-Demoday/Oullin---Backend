package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Perfil_alimentar")
public class PerfilAlimentar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_perfil_alimentar")
    private Long idPerfilAlimentar;

    @Column(name = "procura_dia", length = 200)
    private String procuraDia;

    // Relação N:N com PreferenciaAlimentar
    @ManyToMany
    @JoinTable(
            name = "Perfil_Alimentar_Preferencia",
            joinColumns = @JoinColumn(name = "fk_Perfil_Alimentar_id_perfil_alimentar"),
            inverseJoinColumns = @JoinColumn(name = "fk_Preferencia_Alimentar_id_preferencia_alimentar")
    )
    private List<PreferenciaAlimentar> preferenciasAlimentares = new ArrayList<>();

    // Relação 1:1 com Usuario
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_Usuario_id_usuario", nullable = false, unique = true)
    private Usuario usuario;
}
