package com.util;

import java.util.Properties;

import javax.mail.Message.RecipientType;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import com.sun.mail.util.MailSSLSocketFactory;

/**
 * 邮件发送工具类，用于发送验证码邮件.
 */
public class SendEmail {
	/**
	 * 发送邮件.
	 *
	 * @param to 收件人邮箱地址
	 * @return 发送的验证码字符串，或null表示发送失败
	 */
	public static String sendMail(String to) {
		String username = "2464814664@qq.com"; // 发件人邮箱账号
		String password = "tilevuspzttpebfc"; // 发件人邮箱授权码
		String host = "smtp.qq.com"; // QQ邮箱的SMTP服务器地址
		String protocal = "smtp"; // 邮件传输协议
		// String to = "2464814664@qq.com"; // 收件人邮箱地址
		Properties props = new Properties();
		int a = (int) (Math.random() * 9000 + 1000); // 生成4位随机验证码
		// 配置邮件发送参数
		try {
			// 1. 创建SSL安全套接字工厂
			MailSSLSocketFactory sf = new MailSSLSocketFactory();
			// 2. 设置信任所有主机
			sf.setTrustAllHosts(true);
			// 3. 设置邮件发送参数
			props.put("mail.smtp.auth", true);
			props.put("mail.smtp.ssl.enable", true);
			props.put("mail.smtp.socketFactory", sf);
			// 4. 创建邮件会话
			Session session = Session.getDefaultInstance(props);
			// 5. 创建邮件消息
			MimeMessage message = new MimeMessage(session);
			message.setFrom(new InternetAddress(username)); // 设置发件人
			message.setRecipients(RecipientType.TO, to); // 设置收件人
			message.setSubject("验证码"); // 设置邮件主题
			message.setText(a + "", "utf-8"); // 设置邮件内容为验证码
			// 6. 发送邮件
			Transport transport = session.getTransport(protocal);
			transport.connect(host, username, password);
			transport.sendMessage(message, message.getAllRecipients());
			transport.close();
			return a + ""; // 返回验证码字符串
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null; // 发送失败返回null
	}
}
