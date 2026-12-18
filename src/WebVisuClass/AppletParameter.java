package WebVisuClass;

public class AppletParameter {
    
    private String _Name;
    private String _Value;

    /* Start constructor */
    public AppletParameter() {
    }

    public AppletParameter(String name) {
        if (name == null) {
            AppLogger.warning("name NULL");
            throw new IllegalArgumentException("nNull");
        }
        if (name.length() == 0) {
            AppLogger.warning("name empty");
            throw new IllegalArgumentException("nEmpty");
        }
        this._Name = name;
        this._Value = "";
    }

    public AppletParameter(String name, String value) {
        if (name == null) {
            AppLogger.warning("name NULL");
            throw new IllegalArgumentException("nNull");
        }
        if (name.length() == 0) {
            AppLogger.warning("name empty");
            throw new IllegalArgumentException("nEmpty");
        }
        this._Name = name;
        if (value == null) {
            AppLogger.warning("value NULL");
            throw new IllegalArgumentException("vNull");
        }
        if (value.length() == 0) {
            AppLogger.warning("value empty");
            throw new IllegalArgumentException("vEmpty");
        }
        this._Value = value;
    }

    /* End constructor */

 /* Start accessor */
    public String getName() {
        return _Name;
    }

    public String getValue() {
        return _Value;
    }
    /* End accessor */

 /* Start mutator */
    public void setName(String name) throws IllegalArgumentException {
        if (name == null) {
            AppLogger.warning("name NULL");
            throw new IllegalArgumentException("nNull");
        }
        if (name.length() == 0) {
            AppLogger.warning("name empty");
            throw new IllegalArgumentException("nEmpty");
        }
        this._Name = name;
    }

    public void setValue(String value) throws IllegalArgumentException {
        if (value == null) {
            AppLogger.warning("value NULL");
            throw new IllegalArgumentException("nNull");
        }
        if (value.length() == 0) {
            AppLogger.warning("value empty");
            throw new IllegalArgumentException("nEmpty");
        }
        this._Value = value;
    }
    /* End mutator */
    
    // Overriding compareTo()
    public Integer compareTo(Object object) throws IllegalArgumentException {
        if (object == null) {
            AppLogger.warning("object empty");
            throw new IllegalArgumentException("oNull");
        }
        if (!(object instanceof AppletParameter)) {
            AppLogger.warning("object is not an AppletParameter Oject");
            throw new IllegalArgumentException("oError");
        }
        AppletParameter autre = (AppletParameter) object;
        if (this._Name.compareTo(autre.getName()) == 0) {
            return this._Value.compareTo(autre.getValue());
        }
        return this._Name.compareTo(autre.getName());
    }
}
