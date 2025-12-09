import type { LanguageClientOptions, ServerOptions } from 'vscode-languageclient/node.js';
import * as vscode from 'vscode';
import * as path from 'node:path';
import { LanguageClient, TransportKind } from 'vscode-languageclient/node.js';

let client: LanguageClient;

// This function is called when the extension is activated.
export async function activate(context: vscode.ExtensionContext): Promise<void> {
    client = await startLanguageClient(context);

  const runCmd = vscode.commands.registerCommand('externalDSL.runFile', async () => {
    const editor = vscode.window.activeTextEditor;
    if (!editor) {
      vscode.window.showErrorMessage('No active editor.');
      return;
    }
    const doc = editor.document;

    // Ensure we run only for your DSL
    if (doc.languageId !== 'external-dsl') {
      vscode.window.showErrorMessage('This command only runs on External Dsl files. Current id: ' + doc.languageId);
      return;
    }

    // Save before running
    if (doc.isDirty) {
      await doc.save();
    }

    // Resolve script path relative to workspace
    const wsFolder = vscode.workspace.getWorkspaceFolder(doc.uri);
    if (!wsFolder) {
      vscode.window.showErrorMessage('Open the workspace folder with your project.');
      return;
    }

    //const script = 'run.js'
    const script = 'run_path2.js'

    const scriptPath = path.join(context.extensionPath, '../language/out/', script);
    //vscode.window.showErrorMessage('Workspace folder: ' + context.extensionPath);
    // Create / reuse a terminal
    const termName = 'ExternalDSL Runner';
    let term = vscode.window.terminals.find(t => t.name === termName);
    if (!term) {
      term = vscode.window.createTerminal(termName);
    }
    term.show(true);

    // Use Node to execute the runner with the current file
    // Note: using `node` avoids PowerShell execution-policy issues with npm on Windows
    const filePath = doc.uri.fsPath;

    // On Windows, quote paths; in general, safest to quote
    const cmd = `node "${scriptPath}" "${filePath}"`;

    term.sendText(cmd, true);
  });

  context.subscriptions.push(runCmd);
}


// This function is called when the extension is deactivated.
export function deactivate(): Thenable<void> | undefined {
    if (client) {
        return client.stop();
    }
    return undefined;
}

async function startLanguageClient(context: vscode.ExtensionContext): Promise<LanguageClient> {
    const serverModule = context.asAbsolutePath(path.join('out', 'language', 'main.cjs'));
    // The debug options for the server
    // --inspect=6009: runs the server in Node's Inspector mode so VS Code can attach to the server for debugging.
    // By setting `process.env.DEBUG_BREAK` to a truthy value, the language server will wait until a debugger is attached.
    const debugOptions = { execArgv: ['--nolazy', `--inspect${process.env.DEBUG_BREAK ? '-brk' : ''}=${process.env.DEBUG_SOCKET || '6009'}`] };

    // If the extension is launched in debug mode then the debug server options are used
    // Otherwise the run options are used
    const serverOptions: ServerOptions = {
        run: { module: serverModule, transport: TransportKind.ipc },
        debug: { module: serverModule, transport: TransportKind.ipc, options: debugOptions }
    };

    // Options to control the language client
    const clientOptions: LanguageClientOptions = {
        documentSelector: [{ scheme: '*', language: 'external-dsl' }]
    };

    // Create the language client and start the client.
    const client = new LanguageClient(
        'external-dsl',
        'External DSL',
        serverOptions,
        clientOptions
    );

    // Start the client. This will also launch the server
    await client.start();
    return client;
}