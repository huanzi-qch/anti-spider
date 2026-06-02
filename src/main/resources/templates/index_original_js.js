//搜索事件
document.getElementById('queryInputBtn').addEventListener('click', function(e) {
    table.reload('dataTable', {
        scrollPos: true,
        page: {crr:1},
        where: {
            "query":document.getElementById('queryInput').value,
        },
    });
});

// 输入框回车事件
document.getElementById('queryInput').addEventListener('keypress', function(e) {
    if (e.which === 13 && !e.shiftKey) {
        e.preventDefault()
        document.getElementById('queryInputBtn').click()
    }
});

//初始化表格
let table;
layui.use('table', function(){
    table = layui.table;

    // 已知数据渲染
    table.render({
        elem: '#dataTable',
        url:"/query",
        method:"post",
        where: {
            "query":"",
        },
        ajax: function (origOptions, type) {
            let paramsData = origOptions.data;

            //MD5加签，加盐【_关键字_年月日小时分钟】：_fuck_202606021517
            //年月日小时分钟，这是关键点，有一分钟窗口时间
            let paramsStr = new URLSearchParams(paramsData).toString()+"&t="+new Date().getTime();
            let sign = CryptoJS.MD5(paramsStr+`_fuck_${new Date().getFullYear()}${String(new Date().getMonth() + 1).padStart(2, '0')}${String(new Date().getDate()).padStart(2, '0')}${String(new Date().getHours()).padStart(2, '0')}${String(new Date().getMinutes()).padStart(2, '0')}`).toString();

            $.ajax({
                url: origOptions.url,
                type:origOptions.type,
                data: $.extend({
                    "p_":paramsStr,
                    "s_":sign,
                }, paramsData),
                dataType: origOptions.dataType,
            })
                .done(function (data) {
                    // 调用原始的 success 回调
                    origOptions.success(data);
                })
                .fail(function (xhr, status, error) {
                    // 调用原始的 error 回调
                    origOptions.error(xhr, status, error);
                })
                .always(function (data,status,xhr) {
                    // 调用原始的 complete 回调
                    if (typeof origOptions.complete === "function") {
                        origOptions.complete(data,status,xhr);
                    }
                });
        },
        done: function(data){
            //动态绑定事件
            $(".td-btn").each(function (index, this_) {
                $(this_).off('click').on('click', function (){
                    let id = $(this_).data("id")
                    layer.msg(id,{icon: 0, shade: 0})
                });
            })
        },
        error: function(xhr, status, error){
            if(xhr.responseText.includes("/captcha/captchaImage")){
                window.location.href = "/captcha.html"
            }
        },
        cols: [
            [ //标题栏
                {field: 'id', title: 'ID', width: 80, sort: true},
                {field: 'time', title: '时间', width: 160},
                {field: 'title', title: '标题', minWidth: 300},
                {title: '操作', width: 100,
                    templet: function(d){
                        return `<span class="layui-btn layui-btn-xs td-btn" data-id="${d.id}">查看</span>`
                    }
                },
            ]
        ],
        text: {none: '暂无数据'},
        height: 'full-400',
        skin: 'line', // 表格风格
        even: true,//行斑马模式
        page: true, // 是否显示分页
        limits: [10, 20, 30],
        limit: 10 // 每页默认显示的数量
    });
});