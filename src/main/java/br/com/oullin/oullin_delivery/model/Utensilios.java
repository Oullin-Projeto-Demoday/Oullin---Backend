package br.com.oullin.oullin_delivery.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Utensilio")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Utensilios {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_utensilio")
    private Long idUtensilio;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "foto")
    private byte[] foto;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToMany(mappedBy = "utensilios")
    private List<Pratos> pratos = new ArrayList<>();
}