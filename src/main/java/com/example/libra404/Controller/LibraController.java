package com.example.libra404.Controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.libra404.model.Book;
import com.example.libra404.model.Category;
import com.example.libra404.model.DispKasidasi;
import com.example.libra404.model.Kasidasi;
import com.example.libra404.model.Member;
import com.example.libra404.service.LibraService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/Libra404")
public class LibraController {
    private final LibraService libraService;
    LibraController(LibraService libraService){
        this.libraService = libraService;
    }
    @Autowired
    HttpSession session;

    @GetMapping("/home")
    public String homeDisp(){
        if (session.getAttribute("login") == null){
            session.setAttribute("login", false);
        }
        session.setAttribute("blogin", "home");
        session.setAttribute("bsignup", "home");
        return "home";
    }

    @GetMapping("/loginDisp")
    public String loginDisp(Model model){
        model.addAttribute("loginForm", new Member());
        session.setAttribute("bsignup", "login");
        return "login";
    }

    @PostMapping("/login")
    public String login(@Validated @ModelAttribute("loginForm")Member member, BindingResult result, Model model){
        if (result.hasErrors()){
            model.addAttribute("loginForm", member);
            return "login";
        }
 
        Map<String, String> login_info = new HashMap<>();
        login_info.put("mail", member.getMail());
        login_info.put("password", member.getPassword());

        Member member_info = libraService.findByLoginMember(login_info);
        if (member_info == null){
            model.addAttribute("loginForm", member);
            return "login";
        } else {
            session.setAttribute("loginfo", member_info);
            session.setAttribute("login", true);
            if (session.getAttribute("blogin") == null){
                session.setAttribute("blogin", "home");
            }
            String blogin = (String)session.getAttribute("blogin");
            if (blogin.equals("home")){
                return "redirect:/Libra404/home";
            } else if (blogin.equals("bookshelf")){
                return "redirect:/Libra404/bookshelf";
            } else if (blogin.equals("bdetail")){
                return "redirect:/Libra404/bdetail";
            } else {
                return "redirect:/Libra404/home";
            }
        }
    }

    @GetMapping("/cancelLogin")
    public String cancelLogin(){
        if (session.getAttribute("blogin") == null){
            session.setAttribute("blogin", "home");
        }
        String blogin = (String)session.getAttribute("blogin");
        if (blogin.equals("home")){
            return "redirect:/Libra404/home";
        } else if (blogin.equals("bookshelf")){
            return "redirect:/Libra404/bookshelf";
        } else if (blogin.equals("bdetail")){
            return "redirect:/Libra404/bdetail";
        } else {
            return "redirect:/Libra404/home";
        }
    }

    @GetMapping("/logout")
    public String logout(){
        session.setAttribute("login", false);
        session.setAttribute("loginfo", null);
        return "redirect:/Libra404/home";
    }

    @GetMapping("/signupDisp")
    public String signupDisp(Model model){
        model.addAttribute("signupForm", new Member());
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@Validated @ModelAttribute("signupForm")Member member, BindingResult result, Model model){
        if (result.hasErrors()){
            model.addAttribute("signupForm", member);
            return "signup";
        }
        Integer existing = libraService.findByMailMember((String)member.getMail());
        if (existing != null) {
            model.addAttribute("signupForm", member);
            model.addAttribute("err", "このアドレスは使用できません。");
            return "signup";
        }
        libraService.insertMember(member);
        session.setAttribute("login", true);
        if (session.getAttribute("blogin") == null){
            session.setAttribute("blogin", "home");
        }
        String blogin = (String)session.getAttribute("blogin");
        if (blogin.equals("home")){
            return "home";
        } else if (blogin.equals("bookshelf")){
            return "redirect:/Libra404/bookshelf";
        } else if (blogin.equals("bdetail")){
            return "redirect:/Libra404/bdetail";
        } else {
            return "home";
        }
    }

    @GetMapping("/cancelSignup")
    public String cancelSignup(){
        if (session.getAttribute("bsignup") == null){
            session.setAttribute("bsignup", "home");
        }
        String bsignup = (String)session.getAttribute("bsignup");
        if (bsignup.equals("home")){
            return "home";
        } else if (bsignup.equals("login")){
            return "redirect:/Libra404/loginDisp";
        } else {
            return "home";
        }
    }

    @GetMapping("/acinfoDisp")
    public String acinfoDisp(Model model){
        Member member = (Member)session.getAttribute("loginfo");
        model.addAttribute("member", member);
        return "acinfo";
    }

    @GetMapping("/acinfochangeDisp")
    public String acinfochangeDisp(Model model){
        Member member = (Member)session.getAttribute("loginfo");
        model.addAttribute("acinfochangeForm", member);
        return "acinfochange";
    }

    @PostMapping("/acinfochange")
    public String acinfochange(@Validated @ModelAttribute("acinfochangeForm")Member member, BindingResult result, Model model){
        if(result.hasErrors()){
            model.addAttribute("acinfochangeForm", member);
            return "acinfochange";
        }
        Member tempmember = (Member)session.getAttribute("loginfo");
        member.setMid(tempmember.getMid());
        libraService.updateMember(member);
        session.setAttribute("loginfo", member);
        return "redirect:/Libra404/acinfoDisp";
    }

    @GetMapping("/cancel")
    public String cancel(){
        String blogin = (String)session.getAttribute("blogin");
        if (blogin.equals("home")){
            return "home";
        } else if (blogin.equals("bookshelf")){
            return "redirect:/Libra404/bookshelf";
        } else if (blogin.equals("bdetail")){
            return "redirect:/Libra404/bdetail";
        } else {
            return "home";
        }
    }

    @GetMapping("/bookshelfDisp")
    public String bookshelfDisp(Model model){
        List<Kasidasi> kList = libraService.getKasidasiList();
        List<DispKasidasi> kasibList = new ArrayList<>();
        for(Kasidasi k : kList){
            DispKasidasi diskasi = new DispKasidasi();
            diskasi.setBoid(k.getBoid());
            Book btemp = libraService.findByIdBook(k.getHonid());
            diskasi.setTitle(btemp.getTitle());
            diskasi.setPhoto(btemp.getPhoto());
            diskasi.setBoday(k.getBoday());
            diskasi.setReday(k.getReday());
            kasibList.add(diskasi);
        }
        model.addAttribute("bookList", kasibList);
        return "bookshelf";
    }

    @GetMapping("/searchDisp")
    public String searchDisp(Model model){
        List<Book> bookList = libraService.getBookList();
        model.addAttribute("bookList", bookList);
        List<Category> categoryList = libraService.getCategoryList();
        model.addAttribute("category", categoryList);
        return "search";
    }
}
