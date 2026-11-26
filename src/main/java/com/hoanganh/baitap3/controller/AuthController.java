package com.hoanganh.baitap3.controller;

import com.hoanganh.baitap3.dto.LoginRequest;
import com.hoanganh.baitap3.dto.RegisterRequest;
import com.hoanganh.baitap3.dto.ResetPasswordRequest;
import com.hoanganh.baitap3.entity.User;
import com.hoanganh.baitap3.service.EmailService;
import com.hoanganh.baitap3.service.IUserService;
import com.hoanganh.baitap3.util.OtpUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private static final String COOKIE_REMEMBER = "username";
    private static final long OTP_EXPIRE_MS = 5 * 60 * 1000L;

    private final IUserService userService;
    private final EmailService emailService;

    @GetMapping("/login")
    public String loginPage(
            @CookieValue(value = COOKIE_REMEMBER, required = false) String rememberUsername,
            HttpSession session) {
        if (session.getAttribute("account") != null) {
            return "redirect:/waiting";
        }
        if (rememberUsername != null && !rememberUsername.isBlank()) {
            User user = userService.get(rememberUsername);
            if (user != null && user.getStatus() == 1) {
                session.setAttribute("account", user);
                session.setAttribute("username", user.getUsername());
                return "redirect:/waiting";
            }
        }
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(
            @Valid @ModelAttribute LoginRequest req,
            BindingResult bindingResult,
            HttpSession session,
            HttpServletResponse resp,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("alert", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "login";
        }

        User user = userService.login(req.getUsername().trim(), req.getPassword().trim());
        if (user == null) {
            model.addAttribute("alert", "Tài khoản hoặc mật khẩu không đúng");
            return "login";
        }
        if (user.getStatus() == 0) {
            model.addAttribute("alert", "Tài khoản chưa được kích hoạt! Vui lòng xác thực mã OTP gửi qua email.");
            return "login";
        }

        session.setAttribute("account", user);
        session.setAttribute("username", user.getUsername());

        if ("ok".equals(req.getRemember())) {
            Cookie cookie = new Cookie(COOKIE_REMEMBER, user.getUsername());
            cookie.setMaxAge(30 * 60);
            cookie.setPath("/");
            cookie.setHttpOnly(true);
            resp.addCookie(cookie);
        }
        return "redirect:/waiting";
    }

    @GetMapping("/waiting")
    public String waiting(HttpSession session) {
        User user = (User) session.getAttribute("account");
        if (user == null) {
            return "redirect:/login";
        }
        return (user.getRoleid() == 1 || user.getRoleid() == 2)
                ? "redirect:/admin/categories"
                : "redirect:/home";
    }

    @RequestMapping(value = "/logout", method = {RequestMethod.GET, RequestMethod.POST})
    public String logout(HttpServletRequest req, HttpServletResponse resp) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        String ctx = req.getContextPath().isEmpty() ? "/" : req.getContextPath();
        for (String path : new String[]{"/", ctx}) {
            Cookie cookie = new Cookie(COOKIE_REMEMBER, "");
            cookie.setMaxAge(0);
            cookie.setPath(path);
            resp.addCookie(cookie);
        }
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(
            @Valid @ModelAttribute RegisterRequest req,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("alert", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "register";
        }
        if (!req.getPassword().equals(req.getRepassword())) {
            model.addAttribute("alert", "Mật khẩu xác nhận không khớp!");
            return "register";
        }

        String email = req.getEmail().trim();
        String username = req.getUsername().trim();
        String fullname = req.getFullname().trim();
        String phone = req.getPhone() != null ? req.getPhone().trim() : "";

        if (userService.checkExistEmail(email)) {
            model.addAttribute("alert", "Email đã tồn tại!");
            return "register";
        }
        if (userService.checkExistUsername(username)) {
            model.addAttribute("alert", "Tài khoản đã tồn tại!");
            return "register";
        }

        boolean success = userService.register(username, req.getPassword(), email, fullname, phone);
        if (!success) {
            model.addAttribute("alert", "Đăng ký thất bại! Vui lòng thử lại.");
            return "register";
        }

        String otp = OtpUtil.generateOTP();
        session.setAttribute("REGISTER_OTP", otp);
        session.setAttribute("REGISTER_OTP_EXPIRE", System.currentTimeMillis() + OTP_EXPIRE_MS);
        session.setAttribute("REGISTER_USERNAME", username);
        session.setAttribute("REGISTER_EMAIL", email);

        String body = "<h3>Xin chào " + fullname + ",</h3>"
                + "<p>Mã OTP kích hoạt tài khoản của bạn là: <b style='font-size:20px;color:blue;'>" + otp + "</b></p>"
                + "<p>Mã có hiệu lực trong vòng 5 phút.</p>";
        emailService.sendEmail(email, "Mã xác thực kích hoạt tài khoản - VideoHub", body);

        return "redirect:/verify-otp";
    }

    @GetMapping("/verify-otp")
    public String verifyOtpPage(HttpSession session) {
        if (session.getAttribute("REGISTER_USERNAME") == null) {
            return "redirect:/register";
        }
        return "verify-otp";
    }

    @PostMapping("/verify-otp")
    public String processVerifyOtp(
            @RequestParam(value = "action", required = false) String action,
            @RequestParam(value = "otp", required = false) String enteredOtp,
            HttpSession session,
            Model model) {
        String username = (String) session.getAttribute("REGISTER_USERNAME");
        if (username == null) {
            return "redirect:/register";
        }

        String email = (String) session.getAttribute("REGISTER_EMAIL");
        if ("resend".equalsIgnoreCase(action)) {
            String newOtp = OtpUtil.generateOTP();
            session.setAttribute("REGISTER_OTP", newOtp);
            session.setAttribute("REGISTER_OTP_EXPIRE", System.currentTimeMillis() + OTP_EXPIRE_MS);
            emailService.sendEmail(email, "Mã xác thực kích hoạt tài khoản (Gửi lại)",
                    "<p>Mã OTP mới của bạn là: <b style='font-size:20px;color:blue;'>" + newOtp + "</b></p>");
            model.addAttribute("message", "Đã gửi lại mã OTP tới email của bạn!");
            return "verify-otp";
        }

        if (enteredOtp == null || enteredOtp.isBlank()) {
            model.addAttribute("error", "Vui lòng nhập mã OTP!");
            return "verify-otp";
        }

        Long expireTime = (Long) session.getAttribute("REGISTER_OTP_EXPIRE");
        String sessionOtp = (String) session.getAttribute("REGISTER_OTP");
        if (expireTime == null || System.currentTimeMillis() > expireTime) {
            model.addAttribute("error", "Mã OTP đã hết hạn! Vui lòng nhấn 'Gửi lại mã'.");
            return "verify-otp";
        }

        if (enteredOtp.trim().equals(sessionOtp)) {
            userService.activateUser(username);
            session.removeAttribute("REGISTER_OTP");
            session.removeAttribute("REGISTER_OTP_EXPIRE");
            session.removeAttribute("REGISTER_USERNAME");
            session.removeAttribute("REGISTER_EMAIL");
            model.addAttribute("alert", "Kích hoạt tài khoản thành công! Vui lòng đăng nhập.");
            return "login";
        }

        model.addAttribute("error", "Mã OTP không chính xác!");
        return "verify-otp";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(
            @RequestParam(value = "keyword", required = false) String keyword,
            HttpSession session,
            Model model) {
        if (keyword == null || keyword.isBlank()) {
            model.addAttribute("error", "Vui lòng nhập Email hoặc Tài khoản!");
            return "forgot-password";
        }
        String kw = keyword.trim();
        if (kw.contains("@") && !kw.matches("^[\\w.-]+@([\\w-]+\\.)+[\\w-]{2,}$")) {
            model.addAttribute("error", "Email không đúng định dạng");
            return "forgot-password";
        }

        User user = userService.findByUsernameOrEmail(kw);
        if (user == null) {
            model.addAttribute("error", "Không tìm thấy tài khoản tương ứng!");
            return "forgot-password";
        }

        String otp = OtpUtil.generateOTP();
        session.setAttribute("RESET_OTP", otp);
        session.setAttribute("RESET_OTP_EXPIRE", System.currentTimeMillis() + OTP_EXPIRE_MS);
        session.setAttribute("RESET_USERNAME", user.getUsername());
        session.setAttribute("RESET_EMAIL", user.getEmail());

        String body = "<h3>Xin chào " + user.getFullname() + ",</h3>"
                + "<p>Tài khoản yêu cầu khôi phục mật khẩu: <b>" + user.getUsername() + "</b></p>"
                + "<p>Mã OTP của bạn là: <b style='font-size:20px;color:red;'>" + otp + "</b></p>";
        emailService.sendEmail(user.getEmail(), "Mã OTP đặt lại mật khẩu - VideoHub", body);

        return "redirect:/reset-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(HttpSession session) {
        if (session.getAttribute("RESET_USERNAME") == null) {
            return "redirect:/forgot-password";
        }
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(
            @Valid @ModelAttribute ResetPasswordRequest req,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {
        String username = (String) session.getAttribute("RESET_USERNAME");
        if (username == null) {
            return "redirect:/forgot-password";
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "reset-password";
        }

        Long expireTime = (Long) session.getAttribute("RESET_OTP_EXPIRE");
        String sessionOtp = (String) session.getAttribute("RESET_OTP");
        if (expireTime == null || System.currentTimeMillis() > expireTime) {
            model.addAttribute("error", "Mã OTP đã hết hạn! Vui lòng yêu cầu lại mã mới.");
            return "reset-password";
        }
        if (!req.getOtp().trim().equals(sessionOtp)) {
            model.addAttribute("error", "Mã OTP không chính xác!");
            return "reset-password";
        }
        if (!req.getNewPassword().equals(req.getConfirmPassword())) {
            model.addAttribute("error", "Mật khẩu xác nhận không khớp!");
            return "reset-password";
        }

        userService.updatePassword(username, req.getNewPassword());
        session.removeAttribute("RESET_OTP");
        session.removeAttribute("RESET_OTP_EXPIRE");
        session.removeAttribute("RESET_USERNAME");
        session.removeAttribute("RESET_EMAIL");

        model.addAttribute("alert", "Đặt lại mật khẩu thành công! Vui lòng đăng nhập với mật khẩu mới.");
        return "login";
    }
}
