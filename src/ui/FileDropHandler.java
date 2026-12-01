package ui;

import java.awt.Component;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.io.File;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public final class FileDropHandler {
    public interface Listener {
        void arquivosSoltos(List<Path> arquivos);

        void arrastando(boolean ativo);
    }

    private static final DataFlavor URI_LIST;

    static {
        DataFlavor flavor = null;
        try {
            flavor = new DataFlavor("text/uri-list; class=java.lang.String");
        } catch (ClassNotFoundException ignorado) {
            flavor = null;
        }
        URI_LIST = flavor;
    }

    private FileDropHandler() {
    }

    public static DropTarget instalar(Component componente, Listener listener) {
        return new DropTarget(componente, new DropTargetAdapter() {
            @Override
            public void dragEnter(DropTargetDragEvent evento) {
                atualizar(evento, listener);
            }

            @Override
            public void dragOver(DropTargetDragEvent evento) {
                atualizar(evento, listener);
            }

            @Override
            public void dragExit(DropTargetEvent evento) {
                listener.arrastando(false);
            }

            @Override
            public void drop(DropTargetDropEvent evento) {
                listener.arrastando(false);
                try {
                    List<Path> arquivos = extrair(evento.getTransferable());
                    if (arquivos.isEmpty()) {
                        evento.rejectDrop();
                        return;
                    }
                    evento.acceptDrop(DnDConstants.ACTION_COPY);
                    listener.arquivosSoltos(arquivos);
                    evento.dropComplete(true);
                } catch (Exception e) {
                    evento.dropComplete(false);
                }
            }
        });
    }

    private static void atualizar(DropTargetDragEvent evento, Listener listener) {
        if (podeAceitar(evento.getTransferable())) {
            evento.acceptDrag(DnDConstants.ACTION_COPY);
            listener.arrastando(true);
        } else {
            evento.rejectDrag();
            listener.arrastando(false);
        }
    }

    private static boolean podeAceitar(Transferable transferable) {
        return transferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor)
                || (URI_LIST != null && transferable.isDataFlavorSupported(URI_LIST))
                || transferable.isDataFlavorSupported(DataFlavor.stringFlavor);
    }

    private static List<Path> extrair(Transferable transferable) throws Exception {
        List<Path> arquivos = new ArrayList<>();
        if (transferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
            Object dados = transferable.getTransferData(DataFlavor.javaFileListFlavor);
            if (dados instanceof List<?> lista) {
                for (Object item : lista) {
                    if (item instanceof File arquivo) {
                        arquivos.add(arquivo.toPath());
                    }
                }
            }
            return arquivos;
        }
        if (URI_LIST != null && transferable.isDataFlavorSupported(URI_LIST)) {
            return caminhosDeTexto((String) transferable.getTransferData(URI_LIST));
        }
        if (transferable.isDataFlavorSupported(DataFlavor.stringFlavor)) {
            return caminhosDeTexto((String) transferable.getTransferData(DataFlavor.stringFlavor));
        }
        return arquivos;
    }

    private static List<Path> caminhosDeTexto(String texto) {
        List<Path> arquivos = new ArrayList<>();
        for (String linha : texto.split("\\R")) {
            String valor = linha.trim();
            if (valor.isEmpty() || valor.startsWith("#")) {
                continue;
            }
            try {
                arquivos.add(Paths.get(new URI(valor)));
            } catch (Exception e) {
                try {
                    arquivos.add(Paths.get(valor));
                } catch (Exception ignorado) {
                    continue;
                }
            }
        }
        return arquivos;
    }
}
