package utils;


public class Response<T> {

	boolean ok;
	String msg;
	T data;
	
	
	public Response( boolean pStatus, String pMsg, T pData ) {
		this.ok = pStatus;
		this.msg = pMsg;
		this.data = pData;
	}

	public boolean isOk() {
		return ok;
	}

	public void setOk(boolean ok) {
		this.ok = ok;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}
}
