package br.edu.ifpe.oxefood_api_douglas.api.categoria_produto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaProdutoDTO {

    private Long id;

    @NotBlank(message = "A descrição é de preenchimento obrigatório")
    private String descricao;
}
