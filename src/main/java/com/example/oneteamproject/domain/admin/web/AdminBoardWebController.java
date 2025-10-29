package com.example.oneteamproject.domain.admin.web;

import com.example.oneteamproject.domain.board.service.AdminBoardService;
import com.example.oneteamproject.domain.board.dto.BoardRequestDTO;
import com.example.oneteamproject.domain.board.dto.BoardResponseDTO;
import com.example.oneteamproject.global.common.PagePayload;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/boards")
@PreAuthorize("hasRole('ADMIN')")
public class AdminBoardWebController {

    private final AdminBoardService adminBoardService;

    /** 목록 화면: onlyDeleted=true면 삭제목록 탭 */
    @GetMapping
    public String list(@RequestParam(defaultValue = "false") boolean onlyDeleted,
                       Pageable pageable,
                       Model model,
                       @ModelAttribute("message") String flashMessage) {

        PagePayload<BoardResponseDTO> payload =
                // 서비스는 Page<DTO>를 반환 -> PagePayload로 변환한 wrapper 버전이 있으면 사용하고,
                // 없다면 컨트롤러에서 직접 PagePayload.from(page)로 감싸도 됨.
                PagePayload.from(adminBoardService.findBoards(onlyDeleted, pageable));

        model.addAttribute("page", payload);
        model.addAttribute("onlyDeleted", onlyDeleted);
        model.addAttribute("boardRequest", new BoardRequestDTO());
        model.addAttribute("message", flashMessage);
        return "admin/board/manage";
    }

    /** 생성 */
    @PostMapping
    public String create(@Valid @ModelAttribute("boardRequest") BoardRequestDTO dto,
                         BindingResult bindingResult,
                         RedirectAttributes ra,
                         @RequestParam(defaultValue = "false") boolean onlyDeleted) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("message", "유효하지 않은 입력입니다.");
            return "redirect:/admin/boards?onlyDeleted=" + onlyDeleted;
        }
        adminBoardService.createBoard(dto);
        ra.addFlashAttribute("message", "게시판이 생성되었습니다.");
        return "redirect:/admin/boards?onlyDeleted=" + onlyDeleted;
    }

    /** 수정 */
    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("boardRequest") BoardRequestDTO dto,
                         BindingResult bindingResult,
                         RedirectAttributes ra,
                         @RequestParam(defaultValue = "false") boolean onlyDeleted) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("message", "유효하지 않은 입력입니다.");
            return "redirect:/admin/boards?onlyDeleted=" + onlyDeleted;
        }
        adminBoardService.updateBoard(id, dto);
        ra.addFlashAttribute("message", "게시판이 수정되었습니다.");
        return "redirect:/admin/boards?onlyDeleted=" + onlyDeleted;
    }

    /** 삭제(soft) */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         RedirectAttributes ra,
                         @RequestParam(defaultValue = "false") boolean onlyDeleted) {
        adminBoardService.deleteBoard(id);
        ra.addFlashAttribute("message", "게시판이 삭제되었습니다.");
        return "redirect:/admin/boards?onlyDeleted=" + onlyDeleted;
    }
}
