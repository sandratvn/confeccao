package com.exemplo.confeccao.controller;

import com.exemplo.confeccao.model.Confeccao;
import com.exemplo.confeccao.service.ConfeccaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ConfeccaoController {

    @Autowired
    private ConfeccaoService service;

    // Tela 1: Listagem
    @GetMapping("/")
    public String listar(Model model) {
        model.addAttribute("listaConfeccao", service.listarTodas());
        return "lista"; // refere-se a lista.html
    }

    // Tela 2: Formulário de Nova Tarefa
    @GetMapping("/adicionar")
    public String formAdicionar(Model model) {
        model.addAttribute("confeccao", new Confeccao());
        return "adicionar"; // refere-se a adicionar.html
    }

    @PostMapping("/salvar")
    public String salvarNovo(@ModelAttribute Confeccao confeccao, RedirectAttributes redirectAttributes) {
        try {
            service.salvarNovo(confeccao);
            redirectAttributes.addFlashAttribute("mensagem", "Lote criado com sucesso!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/adicionar";
        }
        return "redirect:/";
    }

    // Tela 3: Formulário de Edição
    @GetMapping("/editar/{id}")
    public String formEditar(@PathVariable Long id, Model model) {
        Confeccao confeccao = service.buscarPorId(id);
        model.addAttribute("confeccao", confeccao);
        return "editar"; // refere-se a editar.html
    }

    @PostMapping("/atualizar")
    public String atualizar(@ModelAttribute Confeccao confeccao,
                            @RequestParam(defaultValue = "false") boolean confirmarMudancaQtd,
                            RedirectAttributes redirectAttributes) {
        try {
            // Nota: A lógica de "pedir confirmação" complexa geralmente exige JS.
            // Aqui, se houver erro de validação (ex: sequencia ou > 5), o service lança exceção.
            service.atualizar(confeccao);
            redirectAttributes.addFlashAttribute("mensagem", "Lote atualizado com sucesso!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/editar/" + confeccao.getId();
        }
        return "redirect:/";
    }

    // Funcionalidade 4: Excluir
    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id) {
        service.excluir(id);
        return "redirect:/";
    }
}