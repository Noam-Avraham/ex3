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
		if (this == value) return true;
	// allow assignment of an anonymous array to a named array of the same element type	
		if (value instanceof TypeArray && ((TypeArray) value).name == null && ((TypeArray) value).elementType == this.elementType)
			return true;
		return false;
	}

	public boolean isComparableTo(Type other)
	{
		if (other instanceof TypeNil) return true;
		if (this == other) return true;
		// same reasoning as isAssignableFrom: an anonymous array (fresh from new T[e])
		// isn't pinned to a named type yet, so it's comparable by element type alone
		if (other instanceof TypeArray && ((TypeArray) other).name == null && ((TypeArray) other).elementType == this.elementType)
			return true;
		return false;
	}
}
