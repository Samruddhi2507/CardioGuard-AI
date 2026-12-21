package org.cardioguard.security;
import jakarta.servlet.*;import jakarta.servlet.http.*;import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;import org.springframework.security.core.authority.SimpleGrantedAuthority;import org.springframework.security.core.context.SecurityContextHolder;import org.springframework.stereotype.Component;import org.springframework.web.filter.OncePerRequestFilter;import java.io.IOException;import java.util.List;
@Component public class JwtFilter extends OncePerRequestFilter{
 private final JwtService jwt;public JwtFilter(JwtService jwt){this.jwt=jwt;}
 @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{String h=request.getHeader("Authorization");if(h!=null&&h.startsWith("Bearer ")&&jwt.valid(h.substring(7))){String token=h.substring(7);var auth=new UsernamePasswordAuthenticationToken(jwt.email(token),null,List.of(new SimpleGrantedAuthority("ROLE_"+jwt.role(token))));SecurityContextHolder.getContext().setAuthentication(auth);}chain.doFilter(request,response);}
}
