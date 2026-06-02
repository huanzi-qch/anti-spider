package qch.huanzi.antispider;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.ShearCaptcha;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.util.Date;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 反爬虫示例
 */
@Controller
@RequestMapping("/")
public class IndexController {

    /**
     * 访问查询页面
     */
    @GetMapping("index.html")
    public ModelAndView index()
    {
        return new ModelAndView("index");
    }

    /**
     * 分页查询接口
     * @param request 请求头
     * @param response 响应头
     * @param p_ 签名参数
     * @param s_ 签名哈希
     * @param page 当前页
     * @param limit 每页数
     * @param query 查询条件
     * @return 数据
     */
    @PostMapping("query")
    @ResponseBody
    public JSONObject query(HttpServletRequest request, HttpServletResponse response, String p_, String s_, Integer page, Integer limit, String query) {
        try {
            //MD5加签，加盐【_关键字_年月日小时分钟】：_fuck_202606021517
            //年月日小时分钟，这是关键点，有一分钟窗口时间
            String sign_ = DigestUtil.md5Hex(p_ + "_fuck_"+DateUtil.format(new Date(), "yyyyMMddHHmm"));
            if(!sign_.equals(s_)){
                throw new RuntimeException("验签失败");
            }

            //防爬验证码，记录每分钟内，访问接口次数
            //可以使用用户登录账号，或IP来进行处理
            String clientIP = JakartaServletUtil.getClientIP(request);
            JSONObject jsonObject = INTERFACE_COUNTER.get(clientIP);
            String yyyyMMddHHmm = DateUtil.format(new Date(), "yyyyMMddHHmm");
            if(jsonObject == null){
                jsonObject = new JSONObject().set("lock",false);
                jsonObject.set(yyyyMMddHHmm, 0);
            }
            Boolean lock = jsonObject.getBool("lock");
            if(lock){
                try {
                    // 重定向到另一个URL，跳验证码
                    response.sendRedirect("/captcha.html");
                    return null;
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            Integer i = jsonObject.getInt(yyyyMMddHHmm);
            if(i == null){
                jsonObject = new JSONObject().set("lock",false);
                jsonObject.set(yyyyMMddHHmm, 0);
            }
            else{
                jsonObject.set(yyyyMMddHHmm, i+1);
                //超过次数就锁定
                if(jsonObject.getInt(yyyyMMddHHmm) > MAX_INTERFACE_COUNTER){
                    jsonObject.set("lock",true);
                }
            }
            INTERFACE_COUNTER.put(clientIP,jsonObject);

            //以下是正常查询业务处理

            // 1. 模拟全量数据
            int count = 100;
            JSONArray allData = new JSONArray();
            for (int j = 1; j <= count; j++) {
                allData.add(new JSONObject()
                        .set("id", j)
                        .set("title", StrUtil.isNotBlank(query) ? query : "模拟测试" + j)
                        .set("time", DateUtil.now())
                );
            }

            // 2. 处理分页参数（防止前端传 null 或非法值导致报错）
            int currentPage = (page == null || page < 1) ? 1 : page;
            int pageSize = (limit == null || limit < 1) ? 10 : limit;

            // 3. 计算分页的起始和结束索引
            int startIndex = (currentPage - 1) * pageSize;
            // 结束索引不能超过总数据量，防止下标越界
            int endIndex = Math.min(startIndex + pageSize, count);

            // 4. 截取当前页的数据
            JSONArray pageData = new JSONArray();
            if (startIndex < count) {
                // 使用 subList 截取，并添加到新的 JSONArray 中
                pageData.addAll(allData.subList(startIndex, endIndex));
            }

            // 5. 返回符合 Layui 等前端框架标准的分页格式
            return new JSONObject()
                    .set("code", 0)
                    .set("query", query)
                    .set("msg", "操作成功")
                    .set("count", count)      // 总记录数
                    .set("data", pageData);   // 当前页的数据列表
        }catch (Exception e){
            e.printStackTrace();

            // 5. 返回符合 Layui 等前端框架标准的分页格式
            return new JSONObject()
                    .set("code", 501)
                    .set("msg", e.getMessage())
                    .set("data", null);
        }
    }

    /**
     * 防爬验证码
     */
    private static final ConcurrentHashMap<String, JSONObject> INTERFACE_COUNTER = new ConcurrentHashMap<>(100);//接口计数器
    private static final Integer MAX_INTERFACE_COUNTER = 10;//最大计数，大于后跳验证码
    private static final String CAPTCHA_CODE_SESSION_KEY = "FUCK_CAPTCHA_CODE";//防爬验证码关键字
    @GetMapping("captcha.html")
    public ModelAndView captcha(){
        return new ModelAndView("captcha");
    }
    @GetMapping("captcha/captchaImage")
    public void captchaImage(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 定义图形验证码的长、宽、验证码字符数、干扰线宽度
        ShearCaptcha captcha = CaptchaUtil.createShearCaptcha(200, 100, 4, 4);

        // 获取生成的验证码文本
        String code = captcha.getCode();
        // 存入 Session，供后续校验使用
        HttpSession session = request.getSession();
        session.setAttribute(CAPTCHA_CODE_SESSION_KEY, code);

        // 设置响应头，禁止浏览器缓存验证码图片
        response.setContentType("image/jpeg");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);

        // 将验证码图片写入响应流，并自动关闭流
        try (ServletOutputStream os = response.getOutputStream()) {
            captcha.write(os);
        }
    }
    @PostMapping("checkCaptcha")
    @ResponseBody
    public JSONObject checkCaptcha(HttpServletRequest request, HttpServletResponse response,String captchaCode){
        HttpSession session = request.getSession();
        Object sessionCaptchaCode = session.getAttribute(CAPTCHA_CODE_SESSION_KEY);
        if(sessionCaptchaCode != null && StrUtil.isNotBlank(captchaCode) && sessionCaptchaCode.equals(captchaCode)){
            //可以使用用户登录账号，或IP来进行处理
            String clientIP = JakartaServletUtil.getClientIP(request);
            //清除限制
            INTERFACE_COUNTER.remove(clientIP);
            return new JSONObject()
                    .set("code", 0)
                    .set("msg", "验证通过！");
        }
        else{
            return new JSONObject()
                    .set("code", 501)
                    .set("msg", "验证失败！");
        }
    }
}
