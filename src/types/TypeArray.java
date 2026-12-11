package types;

public class TypeArray extends Type
{
	public Type elementType;

	public TypeArray(Type elementType, String name)
	{
		this.elementType = elementType;
		this.name = name;
	}

	public boolean isArray() { return true; }

	public boolean isAssignableFrom(Type value)
	{
		if (value instanceof TypeNil) return true;
		return this == value;
		// no subtyping between array types, even over the same element type
	}

	public boolean isComparableTo(Type other)
	{
		if (other instanceof TypeNil) return true;
		return this == other;
	}
}
