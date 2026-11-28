package com.ck.it.typehandler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 将 URL 列表保存为逗号分隔文本；旧的单 URL 数据会读取为单元素列表。
 */
public class StringListTypeHandler extends BaseTypeHandler<List<String>> {
	@Override
	public void setNonNullParameter(
			PreparedStatement ps,
			int index,
			List<String> parameter,
			JdbcType jdbcType
	) throws SQLException {
		ps.setString(index, String.join(",", parameter));
	}

	@Override
	public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
		return parse(rs.getString(columnName));
	}

	@Override
	public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
		return parse(rs.getString(columnIndex));
	}

	@Override
	public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
		return parse(cs.getString(columnIndex));
	}

	private List<String> parse(String value) {
		if (value == null || value.isBlank()) {
			return new ArrayList<>();
		}
		return Arrays.stream(value.split(","))
				.map(String::trim)
				.filter(item -> !item.isBlank())
				.toList();
	}
}
