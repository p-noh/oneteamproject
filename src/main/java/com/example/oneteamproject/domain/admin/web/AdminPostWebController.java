/*
package com.example.oneteamproject.domain.admin.web;

import com.example.oneteamproject.domain.admin.postManage.AdminPostDetailDTO;
import com.example.oneteamproject.domain.admin.postManage.AdminPostSummaryDTO;
import com.example.oneteamproject.domain.admin.postManage.AdminPostService;
import com.example.oneteamproject.global.common.PagePayload;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/posts")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPostWebController {

    private final AdminPostService adminPostService;

    */
/** 목록: 삭제여부 필터 + 페이징 *//*

    @GetMapping
    public String list(@RequestParam(defaultValue = "false") boolean onlyDeleted,
                       Pageable pageable,
                       Model model,
                       @ModelAttribute("message") String flashMessage) {

        Page<AdminPostSummaryDTO> page = adminPostService.findPosts(onlyDeleted, pageable);
        PagePayload<AdminPostSummaryDTO> payload = PagePayload.from(page);

        model.addAttribute("page", payload);
        model.addAttribute("onlyDeleted", onlyDeleted);
        model.addAttribute("message", flashMessage);
        return "admin/postManage";
    }

    */
/** 상세 *//*

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        AdminPostDetailDTO dto = adminPostService.findOne(id);
        model.addAttribute("post", dto);
        return "admin/postDetail";
    }

    */
/** 소프트 삭제 *//*

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @RequestParam(defaultValue = "false") boolean onlyDeleted,
                         org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        adminPostService.softDelete(id);
        ra.addFlashAttribute("message", "게시글이 삭제되었습니다.");
        return "redirect:/admin/posts?onlyDeleted=" + onlyDeleted;
    }
}
*/
package com.example.oneteamproject.domain.admin.web;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 관리자 - 게시글 관리 페이지 (HTML 렌더링용)
 * 실제 데이터는 AdminPostController (REST API)에서 처리
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/posts")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPostWebController {

    @GetMapping
    public String showPostManagementPage(Model model) {
        // 단순히 admin/posts.html 렌더링만 함
        model.addAttribute("headerTitle", "게시글 관리");
        return "admin/posts"; // templates/admin/posts.html
    }
}
