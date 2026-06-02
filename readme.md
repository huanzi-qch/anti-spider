# 反爬虫
爬人者人恒爬之，但，道高一尺魔高一丈。在数据竞争与信息获取愈发激烈的当下，爬虫与反爬虫的博弈从未停歇。本项目致力于构建一套轻量、高效、易集成的反爬虫防护体系，从前端混淆、接口安全、访问风控三层维度，抵御常规爬虫、接口刷取、恶意请求等风险，守护业务数据与接口安全，让恶意爬取无处遁形。

## 技术栈
### 后端
- JDK 17
- SpringBoot 4.0.6
- Hutool 5.8.46（工具类库）

### 前端
- Layui v2.13.7
- jQuery 4.0.0
- Crypto-js 4.2.0
- www.sojson.com 前端JS代码混淆加密

## 核心功能
1. **前端深度防护**
   基于专业免费开放平台【 https://www.sojson.com/jsobfuscator.html 】实现前端关键JS代码混淆加密，开启F12无限debugger防护，有效阻止开发者工具调试、代码扒取与逻辑分析，防破解绝对不可逆，耶稣也无法100%还原，不是我是原作者说的！

2. **接口签名验签**
   得益于代码混淆加密，可实现接口MD5加盐签名+验签机制，杜绝接口参数篡改、重放攻击、非法调用，保证接口请求合法性与数据完整性。

3. **智能访问风控**
   实时监控接口访问频率，触发阈值自动将客户端拉入临时小黑屋，强制弹出验证码校验，拦截高频恶意刷接口行为。

## 项目亮点
- 轻量集成：基于SpringBoot快速搭建，无过度依赖，接入成本低
- 多层防护：前端+接口+风控三位一体，覆盖主流反爬虫场景
- 易用高效：配置化管控频率阈值、MD5加盐验签，无需硬编码修改
- 安全可靠：加盐签名、JS混淆、验证码三重保障，抵御常规爬虫攻击

## 适用场景
- 接口数据防爬取
- 前端页面防调试、防扒站
- 高频接口防刷、防恶意调用
- 中小型项目轻量化反爬虫解决方案


## 仓库地址<br/>
国外：https://github.com/huanzi-qch/anti-spider<br/>
国内：https://gitee.com/huanzi-qch/anti-spider<br/>

## 前往博客查看详情<br/>
具体介绍请看我的博客[《三层硬核防护！轻量化SpringBoot反爬虫系统，彻底拿捏爬虫扒站》](https://www.cnblogs.com/huanzi-qch/p/20272345)<br/>

## [AD广告位](https://huanzi-qch.github.io/file-server/ad/adservice.html) （长期招租，如有需要请私信）<br/>
[【阿里云】阿里云最全的优惠活动聚集地！](https://www.aliyun.com/activity?userCode=ckkryd9h) <br/>
[【腾讯云】腾讯云当前最新优惠活动专区！](https://cloud.tencent.com/act/cps/redirect?redirect=11447&cps_key=e1c9db729edccd479fc902634492bf53) <br/>
<br/>

## 交流群<br/>
有事请加群，有问题进群大家一起交流！<br/>
![](https://huanzi-qch.github.io/file-server/images/qq.png)

## 捐献<br/>
相应的资金支持能更好的持续项目的维护和开发，如果喜欢这个项目，请随意打赏！

| 支付宝 | 微信 |
|  ----  | ----  |
| <img src="https://huanzi-qch.github.io/file-server/images/zhifubao.png"  width="150"> | <img src="https://huanzi-qch.github.io/file-server/images/weixin.png" width="150"> |