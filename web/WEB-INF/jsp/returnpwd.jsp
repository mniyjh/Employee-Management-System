<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<title>中兴企业人事管理系统</title>
<link href="resources/login/style_log.css" rel="stylesheet" type="text/css">
<link rel="stylesheet" type="text/css" href="resources/login/style.css">
<link rel="stylesheet" type="text/css" href="resources/login/userpanel.css">
<link rel="stylesheet" href="resources/layui/css/layui.css">
<script src="resources/layui/layui.js" charset="utf-8"></script>
<script src="resources/jquery.min.js"></script>
<!-- <link rel="stylesheet" type="text/css" href="resources/login/jquery.ui.all.css">
 -->
<script>
  layui.use('layer',
      function () {
        var layer = layui.layer;
        //触发事件
        var active = {
          offset: function (othis) {
            window.location.href = "login";
          }
        };
        $('#layerDemo .layui-btn').on('click', function () {
          var othis = $(this), method = othis.data('method');
          active[method] ? active[method].call(this, othis) : '';
        });
        $('#sendEmail').on('click',function () {
          var id = $("#id").val();
          var password = $("#password").val();
          var email = $("#email").val();
          if (id == "" || password == "" || email == "") {
            layer.msg('工号、密码以及邮箱都不能为空');
            return false;
          } else if (!(/(^[1-9]\d*$)/.test(id))) {
            layer.msg('请输入合法id');
            return false;
          } else {
            $.ajax({
              url: 'sendMail',
              method: 'get',
              data:{"id":id,"newPassword":password,"email":email},
              success: function (data) {
                layer.msg(data);
                // alert(data);
              }
            });
          }
        })
        $('#sure').on('click',function () {
          var id = $("#id").val();
          var password = $("#password").val();
          var email = $("#email").val();
          var securityCode = $("#securityCode").val();
          if (id == "" || password == "" || email == "" || securityCode == "") {
            layer.msg('工号、密码、电子邮箱以及验证码都不能为空');
            return false;
          } else if (!(/(^[1-9]\d*$)/.test(id))) {
            layer.msg('请输入合法id');
            return false;
          } else {
            $.ajax({
              url: 'rePassword',
              method: 'post',
              data:{"id":id,"newPassword":password,"email":email,"securityCode":securityCode},
              success: function (data) {
                if (data == '0') {
                  layer.msg("修改成功！")
                  alert("修改成功")
                  window.location.href = "login";
                }else if (data == '1') {
                  layer.msg("验证码有误，修改失败！")
                  // alert("修改失败")
                }
              }
            });
          }
        })
      })


  function check() {
    var id = $("#id").val();
    var password = $("#password").val();
    if (id == "" || password == "") {
      layer.msg('id和密码不能为空');
      return false;
    } else if (!(/(^[1-9]\d*$)/.test(id))) {
      layer.msg('请输入合法id');
      return false;
    } else {
      return true;
    }
  }

</script>
<style type="text/css">
  html, body {
    width: 100%;
    height: 100%;
  }

  .mui-content {
    background: url(resources/login/1.jpg) bottom center no-repeat #efeff4;
    background-size: 100% 100%;
    width: 100%;
    height: 100%;
    overflow: hidden;
  }

  .font {
    font-size: 50px;
    margin-bottom: 42px;
    text-align: center;
    color: #1E90FF /* #6699FF */;
  }

  .pwmsg {
    font-size: 20px;
    color: red;
  }
</style>
</head>

<body class="mui-content">

<div class="login_m">
  <div class="font">企业员工管理系统</div>
  <form action="rePassword" method="post">
    <div class="login_boder_returnpwd">
      <div class="login_padding" id="login_model">
        <div class="layui-icon layui-icon-username" style="margin-bottom:2px;">&nbsp;工号：</div>
        <label>
          <input type="text" name="id" autocomplete="off" id="id" class="txt_input txt_input2" value="">
        </label>
        <div class="layui-icon layui-icon-password" style="margin-bottom:2px;">&nbsp;新密码：</div>
        <label>
          <input type="password" name="newPassword" id="password" class="txt_input" value="">
        </label>
        <div class="layui-icon layui-icon-password" style="margin-bottom:2px;">&nbsp;输入电子邮箱：</div>
        <input type="text" name="email" style="margin-bottom:2px;" id="email" class="txt_input" value="">
        <a href="#" id="sendEmail" style="color: red">发送验证码</a>
        <div class="layui-icon layui-icon-password" style="margin-bottom:2px;">&nbsp;输入验证码：</div>
        <label>
          <input type="text" name="securityCode" style="margin-bottom:2px;" id="securityCode" class="txt_input" value="">
        </label>

        <div class="rem_sub">
          <label>
            <div class="site-demo-button" id="layerDemo" style="margin-bottom: 0;">
              <a href="javascript:void(0);" id="sure" data-type="auto"
                 class="layui-btn layui-btn-normal layui-btn-danger"
                 style="width:140px; margin-top:10px;float: left;"><span style="color:white;">确认修改</span></a>
              <a href="javascript:void(0);" data-method="offset" data-type="auto"
                 class="layui-btn layui-btn-normal layui-btn-danger"
                 style="width:140px; margin-top:10px;float: right;"><span style="color:white;">返回登录界面</span></a>
            </div>
          </label>
          <c:if test="${!empty error}">
            <div style="color:red;text-align: center;margin-top:10px;">${error}</div>
          </c:if>
        </div>
      </div>
    </div>
  </form>
</div>

</body>
</html>