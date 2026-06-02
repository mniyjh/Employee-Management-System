package com.realm;

import java.util.Set;

import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.SimpleAuthenticationInfo;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.springframework.beans.factory.annotation.Autowired;

import com.service.EmployeeService;
import com.service.PermissionService;
import com.service.RoleService;

/**
 * 数据库领域类，用于处理认证和授权.
 */
public class DatabaseRealm extends AuthorizingRealm {
    @Autowired
    private EmployeeService employeeService; // 注入员工服务
    @Autowired
    private RoleService roleService; // 注入角色服务
    @Autowired
    private PermissionService permissionService; // 注入权限服务

    /**
     * 获取授权信息.
     *
     * @param principalCollection 主体集合
     * @return 授权信息
     */
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principalCollection) {
        // 验证通过
        int id = (int) principalCollection.getPrimaryPrincipal(); // 获取主体的主键ID
        // 通过ID获取角色和权限
        Set<String> roles = roleService.listRoles(id); // 获取角色列表
        // Set<String> permissions = permissionService.listPermissions(id); // 获取权限列表
        SimpleAuthorizationInfo simpleAuthorizationInfo = new SimpleAuthorizationInfo();
        // simpleAuthorizationInfo.setStringPermissions(permissions); // 设置权限集合
        simpleAuthorizationInfo.setRoles(roles); // 设置角色集合
        System.out.println(roles); // 打印角色信息
        return simpleAuthorizationInfo; // 返回授权信息
    }

    /**
     * 获取认证信息.
     *
     * @param token 认证令牌
     * @return 认证信息
     * @throws AuthenticationException 认证异常
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token) throws AuthenticationException {
        // 获取账号ID和密码
        UsernamePasswordToken t = (UsernamePasswordToken) token;
        String sid = token.getPrincipal().toString(); // 获取账号ID字符串
        int id = Integer.valueOf(sid); // 将账号ID字符串转换为整数
        String password = new String(t.getPassword()); // 获取密码
        // 获取数据库中的密码
        String passwordInDB = employeeService.getPassword(id); // 从数据库中获取密码
        if (!passwordInDB.equals(password) || passwordInDB == null) {
            throw new AuthenticationException(); // 如果密码不匹配或为空，则抛出认证异常
        }
        return new SimpleAuthenticationInfo(id, password, getName()); // 返回认证信息
    }
}
