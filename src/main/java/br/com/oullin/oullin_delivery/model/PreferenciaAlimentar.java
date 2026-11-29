package br.com.oullin.oullin_delivery.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Preferencia_Alimentar")
public class PreferenciaAlimentar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_preferencia_alimentar")
    private Long idPreferenciaAlimentar;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;
}
