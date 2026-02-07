package com.example.documentgenerator.utils;

public class AsyncResult {
    private Object result;
    private Throwable error;
    private boolean done = false;

    public Object getResult() throws Exception {
        waitIfUndone();
        return result;
    }

    public AsyncResult setResult(Object result) {
        this.result = result;
        return this;
    }

    public synchronized void resume() {
        done = true;
        notifyAll();
    }

    public synchronized void waitIfUndone() throws Exception {
        try {
            while (!done) {
                this.wait();
            }
        }
        catch(InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
        }
        if (this.error != null) {
            if (error instanceof Exception)
                throw (Exception) error;
            throw new Exception("Asynchronous Error", error);
        }
    }

    public synchronized AsyncResult setError(Throwable e) {
        this.error = e;
        return this;
    }

    public synchronized void reset(){
        result = null;
        done = false;
    }
}
