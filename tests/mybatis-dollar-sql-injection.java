// MyBatis Mapper XML 测试用例
// 注意：此文件用于文档说明，实际测试需要配合 XML mapper 文件

// 以下是在 MyBatis Mapper XML 中的危险用法示例：
// XML 文件示例（如 UserMapper.xml）:

// ruleid: mybatis-dollar-sql-injection
// <select id="getUserByName" resultType="User">
//     SELECT * FROM users WHERE name = '${name}'
// </select>

// ruleid: mybatis-dollar-sql-injection
// <update id="updateUser">
//     UPDATE users SET name = '${user.name}' WHERE id = ${userId}
// </update>

// ok: mybatis-dollar-sql-injection
// <select id="getUserById" resultType="User">
//     SELECT * FROM users WHERE id = #{id}
// </select>

// ok: mybatis-dollar-sql-injection
// <update id="updateUserName">
//     UPDATE users SET name = #{name} WHERE id = #{id}
// </update>

// 安全用法（使用#{}参数化）：
// <select id="safeQuery" resultType="User">
//     SELECT * FROM users WHERE name = #{userName} AND status = #{status}
// </select>
