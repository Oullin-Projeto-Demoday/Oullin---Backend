package br.com.oullin.oullin_delivery.DTO;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class RestaurantesDTO {

    private Long idRestaurante;

    @NotBlank(message = "O CNPJ é obrigatório")
    @Size(min = 14, max = 14, message = "O CNPJ deve conter exatamente 14 caracteres")
    private String cnpj;

    @Size(max = 255, message = "O nome fantasia deve ter no máximo 255 caracteres")
    private String nomeFantasia;

    @Size(max = 100, message = "A razão social deve ter no máximo 100 caracteres")
    private String razaoSocial;

    private String statusOperacionais;

    @NotNull(message = "O status de ativo é obrigatório")
    private Boolean ativo;

    @NotNull(message = "O aceite dos termos é obrigatório")
    private Boolean aceiteTermos;

    @Size(max = 20, message = "A versão dos termos deve ter no máximo 20 caracteres")
    private String versaoTermos;

    @NotNull(message = "A taxa de comissão da plataforma é obrigatória")
    @DecimalMin(value = "0.00", message = "A taxa de comissão não pode ser negativa")
    private BigDecimal taxaComissaoPlataforma;

    @Size(max = 200, message = "A marca deve ter no máximo 200 caracteres")
    private String marca;

    @DecimalMin(value = "0.00", message = "A taxa de entrega não pode ser negativa")
    private BigDecimal taxaEntrega;

    private Integer tempoEntregaMinuto;

    @DecimalMin(value = "0.00", message = "O pedido mínimo não pode ser negativo")
    private BigDecimal pedidoMinimo;

    private Long idEndereco;
    private List<Long> idsPagamentos;
}