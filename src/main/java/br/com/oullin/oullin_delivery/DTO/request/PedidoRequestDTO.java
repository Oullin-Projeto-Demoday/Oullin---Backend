package br.com.oullin.oullin_delivery.DTO.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class PedidoRequestDTO {

    @NotNull(message = "O ID do restaurante é obrigatório")
    private Long idRestaurante;

    private Long idEndereco;

    @NotEmpty(message = "Informe pelo menos um item no pedido")
    @Valid
    private List<ItemPedidoRequestDTO> itens;

    @Size(max = 500, message = "A observação deve ter no máximo 500 caracteres")
    private String observacao;

    // PIX, CARTAO_CREDITO, CARTAO_DEBITO, CARTEIRA_DIGITAL ou VOUCHER
    private String metodoPagamento;
}
